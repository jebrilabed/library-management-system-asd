package library.service;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import library.adapter.PaymentProcessor;
import library.adapter.PaymentResult;
import library.decorator.LoanPlan;
import library.model.Charge;
import library.model.LibraryClock;
import library.model.LibraryItem;
import library.model.LoanRecord;
import library.model.LoanState;
import library.model.Member;
import library.model.MemberType;
import library.observer.EventType;
import library.observer.LibraryEvent;
import library.observer.LibraryEventPublisher;
import library.strategy.FineStrategy;

/** The lending rules. It depends only on interfaces for fines, loan terms and payment. */
public class LendingService {
    private final LibraryClock clock;
    private final LibraryEventPublisher publisher;
    private final PaymentProcessor payments;
    private final Map<MemberType, FineStrategy> fineRules = new EnumMap<>(MemberType.class);
    // List order is the reservation queue order.
    private final List<LoanRecord> records = new ArrayList<>();

    public LendingService(LibraryClock clock, LibraryEventPublisher publisher, PaymentProcessor payments,
                          Map<MemberType, FineStrategy> initialRules) {
        this.clock = clock;
        this.publisher = publisher;
        this.payments = payments;
        fineRules.putAll(initialRules);
    }

    public void setFineRule(MemberType type, FineStrategy rule) {
        fineRules.put(type, rule);
    }

    public FineStrategy fineRule(MemberType type) {
        return fineRules.get(type);
    }

    public BorrowReceipt borrow(Member member, LibraryItem item, LoanPlan plan) {
        Optional<LoanRecord> own = activeRecord(member, item);
        boolean reserved = own.isPresent() && own.get().state() == LoanState.READY;
        if (own.isPresent() && !reserved) {
            throw new LibraryException(own.get().state() == LoanState.ON_LOAN
                    ? "You already have this item." : "You are still waiting for this item.");
        }
        if (!reserved && !isAvailable(item)) {
            throw new LibraryException("Item is not available. You can reserve it.");
        }
        LoanRecord record = own.orElseGet(() -> {
            LoanRecord created = new LoanRecord(member, item, LoanState.READY);
            records.add(created);
            return created;
        });
        record.startLoan(clock.today().plusDays(plan.loanDays()), plan.description());
        Charge fee = member.addCharge(plan.feeCents(), "loan fee for " + item.title());
        publish(EventType.BORROWED, member, "You borrowed " + item.title() + ", due " + record.dueDate() + ".");
        return new BorrowReceipt(record, fee, reserved);
    }

    public void undoBorrow(BorrowReceipt receipt) {
        LoanRecord record = receipt.record();
        require(record.state() == LoanState.ON_LOAN, "This loan has changed and cannot be undone.");
        require(!receipt.fee().isPaid(), "The loan fee is already paid, so the loan cannot be undone.");
        record.member().removeCharge(receipt.fee());
        if (receipt.wasReserved()) {
            record.setState(LoanState.READY);
        } else {
            records.remove(record);
        }
        correction(record, "Loan of " + record.item().title() + " was undone.");
    }

    public ReleaseReceipt giveBack(Member member, LibraryItem item) {
        LoanRecord record = activeRecord(member, item)
                .filter(r -> r.state() == LoanState.ON_LOAN)
                .orElseThrow(() -> new LibraryException("You have not borrowed this item."));
        long daysLate = Math.max(0, ChronoUnit.DAYS.between(record.dueDate(), clock.today()));
        int cents = fineRules.get(member.type()).fineCents(daysLate);
        Charge fine = member.addCharge(cents, "late fine for " + item.title());
        record.setState(LoanState.RETURNED);
        publish(EventType.RETURNED, member, "You returned " + item.title() + ", " + daysLate + " day(s) late.");
        return new ReleaseReceipt(record, LoanState.ON_LOAN, fine, promoteNext(item));
    }

    public LoanRecord reserve(Member member, LibraryItem item) {
        require(activeRecord(member, item).isEmpty(), "You already have or reserved this item.");
        require(!isAvailable(item), "Item is available now. Borrow it instead.");
        LoanRecord record = new LoanRecord(member, item, LoanState.WAITING);
        records.add(record);
        publish(EventType.RESERVED, member, "You reserved " + item.title() + ".");
        return record;
    }

    public void undoReserve(LoanRecord record) {
        require(record.state() == LoanState.WAITING, "This reservation has changed and cannot be undone.");
        records.remove(record);
        correction(record, "Reservation of " + record.item().title() + " was undone.");
    }

    public ReleaseReceipt cancel(Member member, LibraryItem item) {
        LoanRecord record = activeRecord(member, item)
                .filter(r -> r.state() != LoanState.ON_LOAN)
                .orElseThrow(() -> new LibraryException("You have no reservation for this item."));
        LoanState previous = record.state();
        record.setState(LoanState.CANCELLED);
        publish(EventType.CANCELLED, member, "You cancelled your reservation of " + item.title() + ".");
        LoanRecord promoted = previous == LoanState.READY ? promoteNext(item) : null;
        return new ReleaseReceipt(record, previous, null, promoted);
    }

    /** Reverses a return or a cancellation. */
    public void undoRelease(ReleaseReceipt receipt) {
        LoanRecord record = receipt.record();
        LoanRecord promoted = receipt.promoted();
        require(!record.isActive(), "This record has changed and cannot be undone.");
        require(receipt.fine() == null || !receipt.fine().isPaid(),
                "The fine is already paid, so the return cannot be undone.");
        require(promoted == null || promoted.state() == LoanState.READY,
                "The next member has already acted, so this cannot be undone.");
        // The item may have been taken again since; restoring would then lend one copy twice.
        require(records.stream().noneMatch(other -> other != promoted && conflicts(other, record, receipt.previousState())),
                "The item has been borrowed or reserved again, so this cannot be undone.");
        if (receipt.fine() != null) {
            record.member().removeCharge(receipt.fine());
        }
        if (promoted != null) {
            promoted.setState(LoanState.WAITING);
            correction(promoted, promoted.item().title() + " is no longer ready for pickup.");
        }
        record.setState(receipt.previousState());
        correction(record, "Your last action on " + record.item().title() + " was undone.");
    }

    private static boolean conflicts(LoanRecord other, LoanRecord restored, LoanState restoredState) {
        if (other == restored || other.item() != restored.item() || !other.isActive()) {
            return false;
        }
        // A member has one claim per item, and only one record may hold the copy (READY or ON_LOAN).
        return other.member() == restored.member()
                || (restoredState != LoanState.WAITING && other.state() != LoanState.WAITING);
    }

    public PaymentResult payBalance(Member member) {
        int cents = member.balanceCents();
        require(cents > 0, "Nothing to pay.");
        PaymentResult result = payments.pay(member, cents);
        if (result.success()) {
            member.settleAll();
            publish(EventType.PAYMENT, member, "Payment of " + money(cents) + " received.");
        }
        return result;
    }

    /** Called after the date moves, so members are reminded without having to ask. */
    public void sendOverdueReminders() {
        for (LoanRecord record : records) {
            if (record.state() == LoanState.ON_LOAN && record.dueDate().isBefore(clock.today())) {
                publish(EventType.OVERDUE, record.member(),
                        record.item().title() + " was due on " + record.dueDate() + ".");
            }
        }
    }

    public boolean isAvailable(LibraryItem item) {
        return records.stream().noneMatch(r -> r.item() == item && r.isActive());
    }

    public List<LoanRecord> activeRecords(Member member) {
        return records.stream().filter(r -> r.member() == member && r.isActive()).toList();
    }

    public static String money(int cents) {
        return String.format("%d.%02d", cents / 100, cents % 100);
    }

    private Optional<LoanRecord> activeRecord(Member member, LibraryItem item) {
        return records.stream()
                .filter(r -> r.member() == member && r.item() == item && r.isActive())
                .findFirst();
    }

    private LoanRecord promoteNext(LibraryItem item) {
        Optional<LoanRecord> next = records.stream()
                .filter(r -> r.item() == item && r.state() == LoanState.WAITING)
                .findFirst();
        next.ifPresent(r -> {
            r.setState(LoanState.READY);
            publish(EventType.READY_FOR_PICKUP, r.member(), item.title() + " is ready for pickup.");
        });
        return next.orElse(null);
    }

    // A sent message cannot be unsent, so undo announces a correction instead.
    private void correction(LoanRecord record, String message) {
        publish(EventType.CORRECTION, record.member(), message);
    }

    private void publish(EventType type, Member member, String message) {
        publisher.publish(new LibraryEvent(type, member.id(), message));
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new LibraryException(message);
        }
    }
}

package library.controller;

import java.util.List;
import java.util.Map;
import java.util.Set;

import library.command.BorrowCommand;
import library.command.CancelReservationCommand;
import library.command.CommandHistory;
import library.command.ReserveCommand;
import library.command.ReturnCommand;
import library.decorator.AddOn;
import library.decorator.BasicLoan;
import library.decorator.LoanPlan;
import library.model.Category;
import library.model.LibraryClock;
import library.model.LibraryItem;
import library.model.LoanState;
import library.model.Member;
import library.model.MemberType;
import library.observer.AuditLog;
import library.observer.LibrarianDashboard;
import library.observer.MemberInbox;
import library.service.LendingService;
import library.service.LibraryException;
import library.strategy.FineStrategy;

/** MVC controller: turns the view's requests into commands and service calls. */
public class LibraryController {
    private final LendingService service;
    private final Category catalogue;
    private final LibraryClock clock;
    private final Map<String, Member> members;
    private final MemberInbox inbox;
    private final LibrarianDashboard dashboard;
    private final AuditLog auditLog;
    private final CommandHistory history = new CommandHistory();
    private Member current;

    public LibraryController(LendingService service, Category catalogue, LibraryClock clock,
                             Map<String, Member> members, MemberInbox inbox,
                             LibrarianDashboard dashboard, AuditLog auditLog) {
        this.service = service;
        this.catalogue = catalogue;
        this.clock = clock;
        this.members = members;
        this.inbox = inbox;
        this.dashboard = dashboard;
        this.auditLog = auditLog;
    }

    public String login(String memberId) {
        Member member = members.get(memberId.toUpperCase());
        if (member == null) {
            throw new LibraryException("Unknown member id.");
        }
        current = member;
        history.clear();
        return member.name();
    }

    // Undo belongs to one session, so one member can never undo another's actions.
    public void logout() {
        current = null;
        history.clear();
    }

    public String borrow(String itemId, Set<AddOn> addOns) {
        LibraryItem item = item(itemId);
        LoanPlan plan = new BasicLoan(item);
        for (AddOn addOn : addOns) {
            plan = addOn.wrap(plan);
        }
        return history.run(new BorrowCommand(service, member(), item, plan));
    }

    public String giveBack(String itemId) {
        return history.run(new ReturnCommand(service, member(), item(itemId)));
    }

    public String reserve(String itemId) {
        return history.run(new ReserveCommand(service, member(), item(itemId)));
    }

    public String cancel(String itemId) {
        return history.run(new CancelReservationCommand(service, member(), item(itemId)));
    }

    public String undo() {
        return history.undoLast();
    }

    public String pay() {
        return service.payBalance(member()).message();
    }

    public String catalogue() {
        return catalogue.describe("");
    }

    public String account() {
        Member member = member();
        StringBuilder text = new StringBuilder();
        service.activeRecords(member).forEach(r -> {
            text.append(r.item().id()).append(' ').append(r.item().title()).append(": ").append(r.state());
            if (r.state() == LoanState.ON_LOAN) {
                text.append(", due ").append(r.dueDate()).append(", ").append(r.planDescription());
            }
            text.append('\n');
        });
        member.unpaidCharges().forEach(c -> text.append("Owed ")
                .append(LendingService.money(c.cents())).append(": ").append(c.reason()).append('\n'));
        text.append("Balance: ").append(LendingService.money(member.balanceCents()));
        return text.toString();
    }

    public List<String> inbox() {
        return inbox.messagesFor(member().id());
    }

    public List<String> dashboard() {
        return dashboard.tasks();
    }

    public List<String> auditLog() {
        return auditLog.entries();
    }

    public String today() {
        return clock.today().toString();
    }

    public String advanceDays(int days) {
        clock.advance(days);
        service.sendOverdueReminders();
        return "Today is now " + clock.today() + ".";
    }

    public String setFineRule(MemberType type, FineStrategy rule) {
        service.setFineRule(type, rule);
        return type + " members now use: " + rule.name();
    }

    public String fineRuleName(MemberType type) {
        return service.fineRule(type).name();
    }

    private Member member() {
        if (current == null) {
            throw new LibraryException("Log in first.");
        }
        return current;
    }

    private LibraryItem item(String id) {
        return catalogue.findItem(id).orElseThrow(() -> new LibraryException("Unknown item id."));
    }
}

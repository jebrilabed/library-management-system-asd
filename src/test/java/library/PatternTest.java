package library;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import library.adapter.LegacyPayAdapter;
import library.adapter.LegacyPayGateway;
import library.adapter.PaymentResult;
import library.command.CommandHistory;
import library.decorator.*;
import library.model.*;
import library.observer.*;
import library.strategy.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PatternTest {
    @Test
    @DisplayName("Strategy: fines at 0, 1 and many days late")
    void fineRules() {
        assertEquals(0, new StandardFine().fineCents(0));
        assertEquals(100, new StandardFine().fineCents(1));
        assertEquals(1000, new StandardFine().fineCents(10));
        assertEquals(50, new StudentFine().fineCents(1));
        assertEquals(0, new GracePeriodFine().fineCents(3));
        assertEquals(100, new GracePeriodFine().fineCents(4));
    }

    @Test
    @DisplayName("Decorator: three stacked add-ons add up fee, days and description")
    void stackedAddOns() {
        LoanPlan plan = new DamageProtection(new HomeDelivery(new ExtendedPeriod(
                new BasicLoan(new Book("B1", "Design Patterns")))));
        assertEquals(850, plan.feeCents());
        assertEquals(21, plan.loanDays());
        assertEquals("basic loan + 7 extra days + home delivery + damage protection", plan.description());
    }

    @Test
    @DisplayName("Observer: all subscribers are told, a removed one is not")
    void publishing() {
        LibraryEventPublisher publisher = new LibraryEventPublisher();
        List<LibraryEvent> first = new ArrayList<>();
        AuditLog log = new AuditLog();
        LibraryObserver recorder = first::add;
        publisher.subscribe(recorder);
        publisher.subscribe(log);
        publisher.publish(new LibraryEvent(EventType.BORROWED, "M1", "one"));
        publisher.unsubscribe(recorder);
        publisher.publish(new LibraryEvent(EventType.RETURNED, "M1", "two"));
        assertEquals(1, first.size());
        assertEquals(2, log.entries().size());
    }

    @Test
    @DisplayName("Command: undo with an empty history is safe")
    void emptyHistory() {
        assertEquals("Nothing to undo.", new CommandHistory().undoLast());
    }

    @Test
    @DisplayName("Adapter: gateway codes become success or failure results")
    void gatewayCodes() {
        LegacyPayAdapter adapter = new LegacyPayAdapter(new LegacyPayGateway());
        Member good = new Member("M1", "Sara", MemberType.STUDENT, "ACC-1");
        Member bad = new Member("M3", "Lina", MemberType.REGULAR, "OLD-7");
        assertTrue(adapter.pay(good, 500).success());
        assertEquals(new PaymentResult(false, "Amount is over the payment limit."), adapter.pay(good, 10_001));
        assertEquals(new PaymentResult(false, "Payment account is not valid."), adapter.pay(bad, 500));
    }
}

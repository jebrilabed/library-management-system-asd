package library;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

import library.controller.LibraryController;
import library.decorator.AddOn;
import library.model.LibraryClock;
import library.model.MemberType;
import library.service.LibraryException;
import library.strategy.GracePeriodFine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WorkflowTest {
    private static final Set<AddOn> NONE = EnumSet.noneOf(AddOn.class);
    private LibraryController library;

    @BeforeEach
    void setUp() {
        library = App.createController(new LibraryClock(LocalDate.of(2026, 1, 1)));
    }

    @Test
    @DisplayName("Borrow, reserve, return late, pick up and pay")
    void fullWorkflow() {
        library.login("M2");
        library.borrow("B1", NONE);
        library.login("M1");
        assertThrows(LibraryException.class, () -> library.borrow("B1", NONE));
        library.reserve("B1");
        library.advanceDays(16);
        library.login("M2");
        assertTrue(library.giveBack("B1").contains("fine 2.00"));
        assertEquals("Payment accepted.", library.pay());
        assertTrue(library.account().endsWith("Balance: 0.00"));
        library.login("M1");
        assertTrue(library.account().contains("B1 Design Patterns: READY"));
        assertTrue(library.borrow("B1", NONE).contains("due 2026-01-31"));
    }

    @Test
    @DisplayName("Undo borrow removes the loan and its fee")
    void undoBorrow() {
        library.login("M1");
        library.borrow("B1", EnumSet.of(AddOn.HOME_DELIVERY));
        library.undo();
        assertEquals("Balance: 0.00", library.account());
    }

    @Test
    @DisplayName("Undo return restores the loan and puts the queue back")
    void undoReturn() {
        library.login("M2");
        library.borrow("D1", NONE);
        library.login("M1");
        library.reserve("D1");
        library.login("M2");
        library.advanceDays(10);
        library.giveBack("D1");
        library.undo();
        assertTrue(library.account().contains("D1 Planet Earth: ON_LOAN"));
        assertTrue(library.account().endsWith("Balance: 0.00"));
        library.login("M1");
        assertTrue(library.account().contains("D1 Planet Earth: WAITING"));
    }

    @Test
    @DisplayName("Undo reserve and undo cancel")
    void undoReservationActions() {
        library.login("M2");
        library.borrow("B2", NONE);
        library.login("M1");
        library.reserve("B2");
        library.undo();
        assertEquals("Balance: 0.00", library.account());
        library.reserve("B2");
        library.cancel("B2");
        library.undo();
        assertTrue(library.account().contains("B2 Clean Code: WAITING"));
    }

    @Test
    @DisplayName("A paid fine blocks undo of the return")
    void paidFineCannotBeUndone() {
        library.login("M2");
        library.borrow("G1", NONE);
        library.advanceDays(5);
        library.giveBack("G1");
        library.pay();
        LibraryException error = assertThrows(LibraryException.class, library::undo);
        assertTrue(error.getMessage().contains("already paid"));
    }

    @Test
    @DisplayName("Undo cannot create a second loan of the same item")
    void undoCannotDuplicateLoan() {
        library.login("M2");
        library.borrow("B1", NONE);
        library.giveBack("B1");
        library.borrow("B1", EnumSet.of(AddOn.HOME_DELIVERY));
        library.pay();
        assertThrows(LibraryException.class, library::undo);
        assertThrows(LibraryException.class, library::undo);
        assertEquals(1, library.account().split("B1 Design Patterns", -1).length - 1);
    }

    @Test
    @DisplayName("Changing the fine rule at runtime changes the next fine")
    void switchRule() {
        library.setFineRule(MemberType.REGULAR, new GracePeriodFine());
        library.login("M2");
        library.borrow("G1", NONE);
        library.advanceDays(6);
        assertTrue(library.giveBack("G1").contains("fine 0.00"));
    }

    @Test
    @DisplayName("Failed payment keeps the balance")
    void failedPayment() {
        library.login("M3");
        library.borrow("B3", EnumSet.of(AddOn.DAMAGE_PROTECTION));
        assertEquals("Payment account is not valid.", library.pay());
        assertTrue(library.account().endsWith("Balance: 1.50"));
    }

    @Test
    @DisplayName("Overdue items send a reminder to the member and the desk")
    void overdueReminder() {
        library.login("M1");
        library.borrow("G1", NONE);
        library.advanceDays(4);
        assertTrue(library.inbox().stream().anyMatch(m -> m.contains("was due on")));
        assertTrue(library.dashboard().stream().anyMatch(t -> t.startsWith("OVERDUE")));
    }
}

package library;

import java.time.LocalDate;
import java.util.Map;
import java.util.Scanner;

import library.adapter.LegacyPayAdapter;
import library.adapter.LegacyPayGateway;
import library.controller.LibraryController;
import library.model.Book;
import library.model.Category;
import library.model.Dvd;
import library.model.LibraryClock;
import library.model.Magazine;
import library.model.Member;
import library.model.MemberType;
import library.observer.AuditLog;
import library.observer.LibrarianDashboard;
import library.observer.LibraryEventPublisher;
import library.observer.MemberInbox;
import library.service.LendingService;
import library.strategy.StandardFine;
import library.strategy.StudentFine;
import library.view.ConsoleView;

/** The only place that picks concrete classes and wires them together. */
public class App {
    public static void main(String[] args) {
        new ConsoleView(createController(new LibraryClock(LocalDate.now())), new Scanner(System.in)).run();
    }

    public static LibraryController createController(LibraryClock clock) {
        MemberInbox inbox = new MemberInbox();
        LibrarianDashboard dashboard = new LibrarianDashboard();
        AuditLog auditLog = new AuditLog();
        LibraryEventPublisher publisher = new LibraryEventPublisher();
        publisher.subscribe(inbox);
        publisher.subscribe(dashboard);
        publisher.subscribe(auditLog);

        LendingService service = new LendingService(clock, publisher,
                new LegacyPayAdapter(new LegacyPayGateway()),
                Map.of(MemberType.REGULAR, new StandardFine(), MemberType.STUDENT, new StudentFine()));

        Category catalogue = new Category("Catalogue")
                .add(new Category("Books")
                        .add(new Category("Software")
                                .add(new Book("B1", "Design Patterns"))
                                .add(new Book("B2", "Clean Code")))
                        .add(new Category("Novels")
                                .add(new Book("B3", "The Old Man and the Sea"))))
                .add(new Category("Films").add(new Dvd("D1", "Planet Earth")))
                .add(new Category("Magazines").add(new Magazine("G1", "National Geographic")));

        // M3 has an invalid account on purpose, to show a failed payment.
        Map<String, Member> members = Map.of(
                "M1", new Member("M1", "Sara", MemberType.STUDENT, "ACC-1001"),
                "M2", new Member("M2", "Omar", MemberType.REGULAR, "ACC-1002"),
                "M3", new Member("M3", "Lina", MemberType.REGULAR, "OLD-7"));

        return new LibraryController(service, catalogue, clock, members, inbox, dashboard, auditLog);
    }
}

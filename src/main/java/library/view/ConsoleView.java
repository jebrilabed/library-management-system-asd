package library.view;

import java.util.EnumSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;

import library.controller.LibraryController;
import library.decorator.AddOn;
import library.model.MemberType;
import library.service.LibraryException;
import library.strategy.FineStrategy;
import library.strategy.GracePeriodFine;
import library.strategy.StandardFine;
import library.strategy.StudentFine;

/** MVC view: reads input and prints results. It holds no lending rules. */
public class ConsoleView {
    private final LibraryController controller;
    private final Scanner in;

    public ConsoleView(LibraryController controller, Scanner in) {
        this.controller = controller;
        this.in = in;
    }

    public void run() {
        try {
            while (true) {
                System.out.println("\n=== Library (" + controller.today() + ") ===");
                System.out.println("1 Member  2 Librarian  0 Exit");
                switch (ask("Choice")) {
                    case "1" -> memberSession();
                    case "2" -> librarianSession();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Unknown choice.");
                }
            }
        } catch (NoSuchElementException endOfInput) {
            System.out.println("\nGoodbye.");
        }
    }

    private void memberSession() {
        try {
            System.out.println("Welcome, " + controller.login(ask("Member id (M1, M2, M3)")) + ".");
        } catch (LibraryException e) {
            System.out.println(e.getMessage());
            return;
        }
        while (true) {
            System.out.println("\n1 Catalogue  2 Borrow  3 Return  4 Reserve  5 Cancel reservation");
            System.out.println("6 My account  7 My messages  8 Pay  9 Undo  0 Log out");
            String choice = ask("Choice");
            try {
                switch (choice) {
                    case "1" -> System.out.print(controller.catalogue());
                    case "2" -> {
                        String id = ask("Item id");
                        System.out.println(controller.borrow(id, askAddOns()));
                    }
                    case "3" -> System.out.println(controller.giveBack(ask("Item id")));
                    case "4" -> System.out.println(controller.reserve(ask("Item id")));
                    case "5" -> System.out.println(controller.cancel(ask("Item id")));
                    case "6" -> System.out.println(controller.account());
                    case "7" -> print(controller.inbox());
                    case "8" -> System.out.println(controller.pay());
                    case "9" -> System.out.println(controller.undo());
                    case "0" -> {
                        controller.logout();
                        return;
                    }
                    default -> System.out.println("Unknown choice.");
                }
            } catch (LibraryException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void librarianSession() {
        while (true) {
            System.out.println("\n1 Desk dashboard  2 Audit log  3 Advance date  4 Change fine rule  0 Back");
            switch (ask("Choice")) {
                case "1" -> print(controller.dashboard());
                case "2" -> print(controller.auditLog());
                case "3" -> advanceDate();
                case "4" -> changeFineRule();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Unknown choice.");
            }
        }
    }

    private void advanceDate() {
        try {
            System.out.println(controller.advanceDays(Integer.parseInt(ask("Days"))));
        } catch (IllegalArgumentException e) {
            System.out.println("Enter a whole number, 0 or more.");
        }
    }

    private void changeFineRule() {
        for (MemberType type : MemberType.values()) {
            System.out.println(type + " uses " + controller.fineRuleName(type));
        }
        String who = ask("For 1 Regular or 2 Student");
        MemberType type = who.equals("1") ? MemberType.REGULAR : who.equals("2") ? MemberType.STUDENT : null;
        FineStrategy rule = switch (ask("Rule 1 Standard, 2 Student, 3 Grace period")) {
            case "1" -> new StandardFine();
            case "2" -> new StudentFine();
            case "3" -> new GracePeriodFine();
            default -> null;
        };
        System.out.println(type == null || rule == null ? "Unknown choice." : controller.setFineRule(type, rule));
    }

    private Set<AddOn> askAddOns() {
        Set<AddOn> chosen = EnumSet.noneOf(AddOn.class);
        for (AddOn addOn : AddOn.values()) {
            if (ask("Add " + addOn.label() + "? (y/n)").equalsIgnoreCase("y")) {
                chosen.add(addOn);
            }
        }
        return chosen;
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        return in.nextLine().trim();
    }

    private static void print(List<String> lines) {
        if (lines.isEmpty()) {
            System.out.println("(nothing yet)");
        }
        lines.forEach(System.out::println);
    }
}

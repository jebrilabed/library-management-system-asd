package library.model;

import java.time.LocalDate;

/** The life of one member's claim on one item, from reservation to return. */
public class LoanRecord {
    private final Member member;
    private final LibraryItem item;
    private LoanState state;
    private LocalDate dueDate;
    private String planDescription = "";

    public LoanRecord(Member member, LibraryItem item, LoanState state) {
        this.member = member;
        this.item = item;
        this.state = state;
    }

    public Member member() {
        return member;
    }

    public LibraryItem item() {
        return item;
    }

    public LoanState state() {
        return state;
    }

    public void setState(LoanState state) {
        this.state = state;
    }

    public LocalDate dueDate() {
        return dueDate;
    }

    public String planDescription() {
        return planDescription;
    }

    public void startLoan(LocalDate due, String description) {
        state = LoanState.ON_LOAN;
        dueDate = due;
        planDescription = description;
    }

    public boolean isActive() {
        return state == LoanState.WAITING || state == LoanState.READY || state == LoanState.ON_LOAN;
    }
}

package library.decorator;

import library.model.LibraryItem;

/** ConcreteComponent: a free loan with the item's normal length. */
public class BasicLoan implements LoanPlan {
    private final LibraryItem item;

    public BasicLoan(LibraryItem item) {
        this.item = item;
    }

    @Override
    public int feeCents() {
        return 0;
    }

    @Override
    public int loanDays() {
        return item.loanDays();
    }

    @Override
    public String description() {
        return "basic loan";
    }
}

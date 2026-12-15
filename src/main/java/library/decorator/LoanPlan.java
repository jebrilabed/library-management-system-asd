package library.decorator;

/** Component: the terms of one loan. */
public interface LoanPlan {
    int feeCents();

    int loanDays();

    String description();
}

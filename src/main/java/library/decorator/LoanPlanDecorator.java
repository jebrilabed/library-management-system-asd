package library.decorator;

/** Decorator: forwards everything, so each add-on overrides only what it changes. */
public abstract class LoanPlanDecorator implements LoanPlan {
    protected final LoanPlan wrapped;

    protected LoanPlanDecorator(LoanPlan wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public int feeCents() {
        return wrapped.feeCents();
    }

    @Override
    public int loanDays() {
        return wrapped.loanDays();
    }

    @Override
    public String description() {
        return wrapped.description();
    }
}

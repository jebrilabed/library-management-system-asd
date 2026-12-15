package library.decorator;

public class ExtendedPeriod extends LoanPlanDecorator {
    public ExtendedPeriod(LoanPlan wrapped) {
        super(wrapped);
    }

    @Override
    public int feeCents() {
        return super.feeCents() + 200;
    }

    @Override
    public int loanDays() {
        return super.loanDays() + 7;
    }

    @Override
    public String description() {
        return super.description() + " + 7 extra days";
    }
}

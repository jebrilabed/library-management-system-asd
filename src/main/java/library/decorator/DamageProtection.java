package library.decorator;

public class DamageProtection extends LoanPlanDecorator {
    public DamageProtection(LoanPlan wrapped) {
        super(wrapped);
    }

    @Override
    public int feeCents() {
        return super.feeCents() + 150;
    }

    @Override
    public String description() {
        return super.description() + " + damage protection";
    }
}

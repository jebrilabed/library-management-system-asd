package library.decorator;

public class HomeDelivery extends LoanPlanDecorator {
    public HomeDelivery(LoanPlan wrapped) {
        super(wrapped);
    }

    @Override
    public int feeCents() {
        return super.feeCents() + 500;
    }

    @Override
    public String description() {
        return super.description() + " + home delivery";
    }
}

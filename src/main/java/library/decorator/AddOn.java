package library.decorator;

import java.util.function.UnaryOperator;

/** The menu of add-ons; each one knows how to wrap a plan. */
public enum AddOn {
    EXTENDED_PERIOD("7 extra days (2.00)", ExtendedPeriod::new),
    HOME_DELIVERY("home delivery (5.00)", HomeDelivery::new),
    DAMAGE_PROTECTION("damage protection (1.50)", DamageProtection::new);

    private final String label;
    private final UnaryOperator<LoanPlan> wrapper;

    AddOn(String label, UnaryOperator<LoanPlan> wrapper) {
        this.label = label;
        this.wrapper = wrapper;
    }

    public String label() {
        return label;
    }

    public LoanPlan wrap(LoanPlan plan) {
        return wrapper.apply(plan);
    }
}

package library.strategy;

public class GracePeriodFine implements FineStrategy {
    private static final int FREE_DAYS = 3;

    @Override
    public int fineCents(long daysLate) {
        return (int) Math.max(0, daysLate - FREE_DAYS) * 100;
    }

    @Override
    public String name() {
        return "grace period (3 free days, then 1.00 per day)";
    }
}

package library.strategy;

public class StandardFine implements FineStrategy {
    @Override
    public int fineCents(long daysLate) {
        return (int) Math.max(0, daysLate) * 100;
    }

    @Override
    public String name() {
        return "standard (1.00 per day)";
    }
}

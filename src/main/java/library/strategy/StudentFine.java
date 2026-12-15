package library.strategy;

public class StudentFine implements FineStrategy {
    @Override
    public int fineCents(long daysLate) {
        return (int) Math.max(0, daysLate) * 50;
    }

    @Override
    public String name() {
        return "student (0.50 per day)";
    }
}

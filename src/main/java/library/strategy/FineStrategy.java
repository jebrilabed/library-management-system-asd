package library.strategy;

/** Strategy: how a late return is priced. */
public interface FineStrategy {
    int fineCents(long daysLate);

    String name();
}

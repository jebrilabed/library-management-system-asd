package library.model;

/** One amount a member owes. Money is kept in cents to avoid rounding errors. */
public class Charge {
    private final int cents;
    private final String reason;
    private boolean paid;

    public Charge(int cents, String reason) {
        this.cents = cents;
        this.reason = reason;
    }

    public int cents() {
        return cents;
    }

    public String reason() {
        return reason;
    }

    public boolean isPaid() {
        return paid;
    }

    void markPaid() {
        paid = true;
    }
}

package library.model;

import java.util.ArrayList;
import java.util.List;

public class Member {
    private final String id;
    private final String name;
    private final MemberType type;
    private final String paymentAccount;
    private final List<Charge> charges = new ArrayList<>();

    public Member(String id, String name, MemberType type, String paymentAccount) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.paymentAccount = paymentAccount;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public MemberType type() {
        return type;
    }

    public String paymentAccount() {
        return paymentAccount;
    }

    public Charge addCharge(int cents, String reason) {
        Charge charge = new Charge(cents, reason);
        if (cents > 0) {
            charges.add(charge);
        }
        return charge;
    }

    public void removeCharge(Charge charge) {
        charges.remove(charge);
    }

    public int balanceCents() {
        return charges.stream().filter(c -> !c.isPaid()).mapToInt(Charge::cents).sum();
    }

    public List<Charge> unpaidCharges() {
        return charges.stream().filter(c -> !c.isPaid()).toList();
    }

    public void settleAll() {
        charges.forEach(Charge::markPaid);
    }
}

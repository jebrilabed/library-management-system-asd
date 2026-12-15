package library.adapter;

import library.model.Member;

/** Adapter: turns a Member into an account string and result codes into messages. */
public class LegacyPayAdapter implements PaymentProcessor {
    private final LegacyPayGateway gateway;

    public LegacyPayAdapter(LegacyPayGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public PaymentResult pay(Member member, int cents) {
        int code = gateway.makeTxn(member.paymentAccount(), cents);
        return switch (code) {
            case LegacyPayGateway.OK -> new PaymentResult(true, "Payment accepted.");
            case LegacyPayGateway.BAD_ACCOUNT -> new PaymentResult(false, "Payment account is not valid.");
            case LegacyPayGateway.LIMIT_EXCEEDED -> new PaymentResult(false, "Amount is over the payment limit.");
            default -> new PaymentResult(false, "Payment failed (code " + code + ").");
        };
    }
}

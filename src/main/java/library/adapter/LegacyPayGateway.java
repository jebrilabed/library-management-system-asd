package library.adapter;

/** Adaptee: a simulated old third-party component that we are not allowed to change. */
public class LegacyPayGateway {
    public static final int OK = 0;
    public static final int BAD_ACCOUNT = 14;
    public static final int LIMIT_EXCEEDED = 51;

    private static final long LIMIT_CENTS = 10_000;

    public int makeTxn(String accountRef, long amountInCents) {
        if (accountRef == null || !accountRef.startsWith("ACC-")) {
            return BAD_ACCOUNT;
        }
        return amountInCents > LIMIT_CENTS ? LIMIT_EXCEEDED : OK;
    }
}

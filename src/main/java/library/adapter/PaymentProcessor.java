package library.adapter;

import library.model.Member;

/** Target: the interface the library wants to work with. */
public interface PaymentProcessor {
    PaymentResult pay(Member member, int cents);
}

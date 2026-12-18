package dev.toolstack.checkout;

import org.springframework.stereotype.Component;

/** Stands in for a slow external payment API: every charge takes 4 seconds. Simulated, so the demo is repeatable. */
@Component
public class PaymentApi {
    public static final long CHARGE_MILLIS = 4_000;

    public void charge(long orderId) {
        try {
            Thread.sleep(CHARGE_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}

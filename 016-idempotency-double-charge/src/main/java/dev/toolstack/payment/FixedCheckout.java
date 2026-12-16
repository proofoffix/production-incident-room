package dev.toolstack.payment;

import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** The fix: one idempotency key per checkout, sent again on every retry. */
@Service
public class FixedCheckout {
    private final PaymentGateway gateway;

    public FixedCheckout(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public void pay(long orderId, BigDecimal amount) {
        String key = UUID.randomUUID().toString();                // made ONCE, before the retry loop
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                gateway.charge(key, orderId, amount);             // same key -> the gateway charges once
                System.out.println("attempt " + attempt + ": POST /charges (Idempotency-Key " + key.substring(0, 8) + ") -> 200 OK");
                return;
            } catch (GatewayTimeoutException e) {
                System.out.println("attempt " + attempt + ": POST /charges (Idempotency-Key " + key.substring(0, 8) + ") -> "
                    + e.getMessage() + ", retrying...");
            }
        }
    }
}

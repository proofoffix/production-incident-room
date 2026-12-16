package dev.toolstack.payment;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;

/** The incident: on a timeout, retry the charge. Each retry is a brand-new payment. */
@Service
public class BuggyCheckout {
    private final PaymentGateway gateway;

    public BuggyCheckout(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public void pay(long orderId, BigDecimal amount) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                gateway.charge(orderId, amount);                  // BUG: nothing ties attempt 2 to attempt 1
                System.out.println("attempt " + attempt + ": POST /charges -> 200 OK");
                return;
            } catch (GatewayTimeoutException e) {
                System.out.println("attempt " + attempt + ": POST /charges -> " + e.getMessage() + ", retrying...");
            }
        }
    }
}

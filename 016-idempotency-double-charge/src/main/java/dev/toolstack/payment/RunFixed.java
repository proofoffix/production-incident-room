package dev.toolstack.payment;

import java.math.BigDecimal;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/** Shot 5: same network blip, same retry, one charge. */
public class RunFixed {
    public static void main(String[] args) {
        try (ConfigurableApplicationContext ctx = SpringApplication.run(PaymentApplication.class, args)) {
            PaymentGateway gateway = ctx.getBean(PaymentGateway.class);
            gateway.dropNextReply();
            ctx.getBean(FixedCheckout.class).pay(1042, new BigDecimal("49.99"));

            System.out.println();
            gateway.printCharges(1042);
            System.out.println();
            System.out.println("==================================================");
            System.out.println("  FIXED: ORDER #1042 CHARGED " + gateway.chargesFor(1042) + " TIME");
            System.out.println("  customer paid $49.99, bank took $" + gateway.totalCharged(1042));
            System.out.println("==================================================");
        }
    }
}

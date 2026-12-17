package dev.toolstack.payment;

import java.math.BigDecimal;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/** Shot 1: run this. The customer pays once and is charged twice. */
public class RunBuggy {
    public static void main(String[] args) {
        try (ConfigurableApplicationContext ctx = SpringApplication.run(PaymentApplication.class, args)) {
            PaymentGateway gateway = ctx.getBean(PaymentGateway.class);
            gateway.dropNextReply();                              // the network blip
            ctx.getBean(BuggyCheckout.class).pay(1042, new BigDecimal("4800"));

            int charges = gateway.chargesFor(1042);
            System.out.println();
            gateway.printCharges(1042);
            System.out.println();
            System.out.println("==================================================");
            System.out.println("  BUG: ORDER #1042 CHARGED " + charges + " TIMES");
            System.out.println(String.format("  customer paid Rs 4,800, bank took Rs %,.0f", gateway.totalCharged(1042)));
            System.out.println("==================================================");
        }
    }
}

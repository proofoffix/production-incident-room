package dev.toolstack.payment;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/** Long-form beat "why not just check first?": the client times out at 100 ms and retries while attempt 1 is still running. */
public class RunCheckFirstRace {
    public static void main(String[] args) throws Exception {
        try (ConfigurableApplicationContext ctx = SpringApplication.run(PaymentApplication.class, args)) {
            CheckFirstGateway gateway = ctx.getBean(CheckFirstGateway.class);
            String key = "key-1042";
            BigDecimal price = new BigDecimal("49.99");

            System.out.println("attempt 1: POST /charges (Idempotency-Key key-1042) ... no reply after 100 ms");
            CompletableFuture<Void> first = CompletableFuture.runAsync(() -> gateway.charge(key, 1042, price));
            Thread.sleep(100);
            System.out.println("attempt 2: POST /charges (Idempotency-Key key-1042) ... same key, sent again");
            gateway.charge(key, 1042, price);
            first.get();

            System.out.println();
            System.out.println("==================================================");
            System.out.println("  SAME KEY, CHECKED FIRST: CHARGED " + gateway.chargesFor(1042) + " TIMES");
            System.out.println("  both SELECTs ran before either INSERT");
            System.out.println("==================================================");
        }
    }
}

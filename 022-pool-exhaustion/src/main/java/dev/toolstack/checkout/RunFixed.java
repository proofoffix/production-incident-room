package dev.toolstack.checkout;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/** Shot 5: same 100 checkouts, same pool of 10, slow call moved out of the transaction. */
public class RunFixed {
    public static void main(String[] args) throws Exception {
        try (ConfigurableApplicationContext ctx = SpringApplication.run(CheckoutApplication.class)) {
            HikariDataSource ds = ctx.getBean(HikariDataSource.class);
            System.out.println("Pool: maximumPoolSize=" + ds.getMaximumPoolSize() + ", connectionTimeout=" + ds.getConnectionTimeout() + " ms");
            SaleNight.Result r = SaleNight.run(ctx.getBean(FixedCheckout.class), 100, 1);

            System.out.println("==================================================");
            System.out.println("  FIXED: " + r.requests() + " CHECKOUTS -> " + r.ok() + " OK, " + r.failed() + " TIMED OUT");
            System.out.printf("  (same pool of %d, %.1f s total)%n", ds.getMaximumPoolSize(), r.seconds());
            System.out.println("==================================================");
        }
    }
}

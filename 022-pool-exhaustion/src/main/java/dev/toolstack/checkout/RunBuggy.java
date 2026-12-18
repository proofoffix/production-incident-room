package dev.toolstack.checkout;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/** Shot 1: 100 checkouts at once. App up, DB up, and 20 of them still time out. */
public class RunBuggy {
    public static void main(String[] args) throws Exception {
        try (ConfigurableApplicationContext ctx = SpringApplication.run(CheckoutApplication.class)) {
            HikariDataSource ds = ctx.getBean(HikariDataSource.class);
            System.out.println("Pool: maximumPoolSize=" + ds.getMaximumPoolSize() + ", connectionTimeout=" + ds.getConnectionTimeout() + " ms");
            System.out.println("Sale night: 100 checkouts at once. Payment API takes 4 s. Waiting...");
            SaleNight.Result r = SaleNight.run(ctx.getBean(BuggyCheckout.class), 100, 1);

            System.out.println();
            System.out.println("ERROR: " + r.firstError());
            System.out.println("==================================================");
            System.out.println("  BUG: " + r.requests() + " CHECKOUTS -> " + r.ok() + " OK, " + r.failed() + " TIMED OUT");
            System.out.printf("  (pool of %d, each connection held 4 s, %.1f s total)%n", ds.getMaximumPoolSize(), r.seconds());
            System.out.println("==================================================");
        }
    }
}

package dev.toolstack.orders;

import java.util.List;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/** Shot 1: one GET /orders. Watch the SQL flood, then the count. */
public class RunBuggy {
    public static void main(String[] args) {
        try (ConfigurableApplicationContext ctx = SpringApplication.run(OrdersApplication.class, "--spring.jpa.show-sql=true")) {
            BuggyOrderSummary api = ctx.getBean(BuggyOrderSummary.class);
            SqlCounter.Result<List<String>> r = ctx.getBean(SqlCounter.class).count(api::listOrders);

            System.out.println();
            System.out.println("==================================================");
            System.out.println("  BUG: 1 API CALL -> " + r.queries() + " SQL QUERIES");
            System.out.println("  (" + r.value().size() + " orders: 1 query + 1 per order)");
            System.out.println("==================================================");
        }
    }
}

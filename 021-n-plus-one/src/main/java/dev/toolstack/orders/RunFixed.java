package dev.toolstack.orders;

import java.util.List;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/** Shot 5: same API call with @EntityGraph. */
public class RunFixed {
    public static void main(String[] args) {
        try (ConfigurableApplicationContext ctx = SpringApplication.run(OrdersApplication.class, "--spring.jpa.show-sql=true")) {
            FixedOrderSummary api = ctx.getBean(FixedOrderSummary.class);
            SqlCounter.Result<List<String>> r = ctx.getBean(SqlCounter.class).count(api::listOrders);

            System.out.println();
            System.out.println("==================================================");
            System.out.println("  FIXED: 1 API CALL -> " + r.queries() + " SQL QUERY");
            System.out.println("  (" + r.value().size() + " orders, items fetched with a JOIN)");
            System.out.println("==================================================");
        }
    }
}

package dev.toolstack.flashsale;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/** Shot 1: 100 phones, 130 buyers at once. */
public class RunBuggy {
    public static void main(String[] args) throws Exception {
        try (ConfigurableApplicationContext ctx = SpringApplication.run(FlashSaleApplication.class, args)) {
            BuggyFlashSale sale = ctx.getBean(BuggyFlashSale.class);
            FlashSaleRunner.Result r = ctx.getBean(FlashSaleRunner.class)
                .run(100, 130, buyer -> sale.buy(FlashSaleRunner.PHONE, buyer));

            System.out.println("phones in stock : " + r.stockAtStart());
            System.out.println("buyers          : " + r.buyers());
            System.out.println("stock left      : " + r.stockLeft());
            System.out.println();
            System.out.println("==================================================");
            System.out.println("  BUG: " + r.ordersCreated() + " ORDERS CONFIRMED. WE HAD " + r.stockAtStart() + " PHONES.");
            System.out.println("  STOCK: " + r.stockLeft());
            System.out.println("==================================================");
        }
    }
}

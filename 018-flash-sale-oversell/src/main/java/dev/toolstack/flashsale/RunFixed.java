package dev.toolstack.flashsale;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/** Shot 5: same sale, atomic UPDATE ... WHERE stock > 0. */
public class RunFixed {
    public static void main(String[] args) throws Exception {
        try (ConfigurableApplicationContext ctx = SpringApplication.run(FlashSaleApplication.class, args)) {
            FixedFlashSale sale = ctx.getBean(FixedFlashSale.class);
            FlashSaleRunner.Result r = ctx.getBean(FlashSaleRunner.class)
                .run(100, 130, buyer -> sale.buy(FlashSaleRunner.PHONE, buyer));

            System.out.println("phones in stock : " + r.stockAtStart());
            System.out.println("buyers          : " + r.buyers());
            System.out.println("stock left      : " + r.stockLeft());
            System.out.println();
            System.out.println("==================================================");
            System.out.println("  FIXED: " + r.ordersCreated() + " ORDERS CONFIRMED, " + (r.buyers() - r.ordersCreated()) + " GOT 'SOLD OUT'");
            System.out.println("  STOCK: " + r.stockLeft());
            System.out.println("==================================================");
        }
    }
}

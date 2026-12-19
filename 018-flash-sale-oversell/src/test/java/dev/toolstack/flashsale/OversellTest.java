package dev.toolstack.flashsale;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OversellTest {

    @Autowired FlashSaleRunner runner;
    @Autowired BuggyFlashSale buggy;
    @Autowired FixedFlashSale fixed;
    @Autowired FlashSaleService service;
    @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;

    @Test
    void readCheckWriteSellsMoreThanWeHave() throws Exception {
        FlashSaleRunner.Result r = runner.run(100, 130, b -> buggy.buy(FlashSaleRunner.PHONE, b));

        assertThat(r.ordersCreated()).as("the bug: every buyer passed the stale check").isEqualTo(130);
        assertThat(r.stockLeft()).as("and stock went below zero").isEqualTo(-30);
    }

    @Test
    void atomicConditionalUpdateSellsExactlyTheStock() throws Exception {
        FlashSaleRunner.Result r = runner.run(100, 130, b -> fixed.buy(FlashSaleRunner.PHONE, b));

        assertThat(r.ordersCreated()).as("the fix").isEqualTo(100);
        assertThat(r.stockLeft()).isZero();
        assertThat(r.buyers() - r.ordersCreated()).as("safely rejected").isEqualTo(30);
    }

    @Test
    void productionStyleServiceSellsExactlyTheStock() throws Exception {
        FlashSaleRunner.Result r = runner.run(100, 130, b -> service.buy(FlashSaleRunner.PHONE, b));

        assertThat(r.ordersCreated()).isEqualTo(100);
        assertThat(r.stockLeft()).isZero();
        assertThat(r.buyers() - r.ordersCreated()).isEqualTo(30);
    }

    @Test
    void checkConstraintMakesTheBuggyCodeFailLoudly() throws Exception {
        jdbc.update("UPDATE products SET stock = 100");                 // an earlier run may have left -30
        jdbc.execute("ALTER TABLE products ADD CONSTRAINT stock_never_negative CHECK (stock >= 0)");
        try {
            AtomicInteger loudFailures = new AtomicInteger();
            FlashSaleRunner.Result r = runner.run(100, 130, b -> {
                try {
                    return buggy.buy(FlashSaleRunner.PHONE, b);
                } catch (org.springframework.dao.DataAccessException e) {
                    loudFailures.incrementAndGet();          // the database refused stock below zero
                    return false;
                }
            });
            System.out.printf("GUARDRAIL: %d ORDERS, %d LOUD FAILURES, STOCK: %d%n", r.ordersCreated(), loudFailures.get(), r.stockLeft());
            assertThat(r.stockLeft()).as("never below zero").isZero();
            assertThat(r.ordersCreated()).isEqualTo(100);
            assertThat(loudFailures.get()).as("the bug fails loudly").isEqualTo(30);
        } finally {
            jdbc.execute("ALTER TABLE products DROP CONSTRAINT stock_never_negative");
        }
    }
}

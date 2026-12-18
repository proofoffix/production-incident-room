package dev.toolstack.flashsale;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OversellTest {

    @Autowired FlashSaleRunner runner;
    @Autowired BuggyFlashSale buggy;
    @Autowired FixedFlashSale fixed;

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
}

package dev.toolstack.orders;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class NPlusOneTest {

    @Autowired BuggyOrderSummary buggy;
    @Autowired FixedOrderSummary fixed;
    @Autowired SqlCounter sql;

    @Test
    void lazyItemsCostOneQueryPerOrder() {
        SqlCounter.Result<?> r = sql.count(buggy::listOrders);

        assertThat(r.queries()).as("the bug: 1 + 500").isEqualTo(501);
    }

    @Test
    void ordersThenAllItemsCostTwoQueries() {
        SqlCounter.Result<?> r = sql.count(fixed::listOrders);

        assertThat(r.queries()).as("the fix: 1 + 1").isEqualTo(2);
        assertThat(fixed.listOrders()).hasSize(500).contains("customer-1: 2 items");
    }
}

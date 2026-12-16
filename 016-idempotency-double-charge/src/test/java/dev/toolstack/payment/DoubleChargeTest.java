package dev.toolstack.payment;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class DoubleChargeTest {

    @Autowired BuggyCheckout buggy;
    @Autowired FixedCheckout fixed;
    @Autowired PaymentGateway gateway;
    @Autowired JdbcTemplate jdbc;

    final BigDecimal price = new BigDecimal("49.99");

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM charges");
        gateway.dropNextReply();          // charge succeeds, reply is lost: the client sees a timeout
    }

    @Test
    void retryWithoutAKeyChargesTwice() {
        buggy.pay(1042, price);

        assertThat(gateway.chargesFor(1042)).as("the bug: one purchase, two charges").isEqualTo(2);
        assertThat(gateway.totalCharged(1042)).isEqualByComparingTo("99.98");
    }

    @Test
    void retryWithTheSameIdempotencyKeyChargesOnce() {
        fixed.pay(1042, price);

        assertThat(gateway.chargesFor(1042)).as("the fix: the retry is recognised").isEqualTo(1);
        assertThat(gateway.totalCharged(1042)).isEqualByComparingTo("49.99");
    }
}

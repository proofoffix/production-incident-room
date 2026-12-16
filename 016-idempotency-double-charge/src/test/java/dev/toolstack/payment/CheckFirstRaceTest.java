package dev.toolstack.payment;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** A retry that overlaps the first request: SELECT-then-INSERT double-charges, the UNIQUE constraint doesn't. */
@SpringBootTest
class CheckFirstRaceTest {

    @Autowired CheckFirstGateway checkFirst;
    @Autowired PaymentGateway unique;
    @Autowired JdbcTemplate jdbc;

    final BigDecimal price = new BigDecimal("49.99");

    @BeforeEach
    void clean() {
        jdbc.update("DELETE FROM charges");
        jdbc.update("DELETE FROM charges_check_first");
    }

    @Test
    void checkingFirstStillChargesTwiceWhenRetriesOverlap() throws Exception {
        CompletableFuture<Void> first = CompletableFuture.runAsync(() -> checkFirst.charge("key-1042", 1042, price));
        Thread.sleep(100);                                    // client timeout, then retry with the SAME key
        checkFirst.charge("key-1042", 1042, price);
        first.get();

        assertThat(checkFirst.chargesFor(1042)).as("check-then-act race").isEqualTo(2);
    }

    @Test
    void uniqueConstraintChargesOnceEvenWhenRetriesOverlap() throws Exception {
        CompletableFuture<Void> first = CompletableFuture.runAsync(() -> unique.charge("key-1042", 1042, price));
        unique.charge("key-1042", 1042, price);               // at the same moment
        first.get();

        assertThat(unique.chargesFor(1042)).as("the database refuses the second row").isEqualTo(1);
    }
}

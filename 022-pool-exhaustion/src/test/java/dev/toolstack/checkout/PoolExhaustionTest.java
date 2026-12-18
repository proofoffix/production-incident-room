package dev.toolstack.checkout;

import static org.assertj.core.api.Assertions.assertThat;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PoolExhaustionTest {

    @Autowired HikariDataSource ds;
    @Autowired BuggyCheckout buggy;
    @Autowired FixedCheckout fixed;

    @Test
    void hikariDefaults() {
        assertThat(ds.getMaximumPoolSize()).isEqualTo(10);
        assertThat(ds.getConnectionTimeout()).isEqualTo(30_000);
    }

    @Test
    void slowCallInsideTransactionStarvesThePool() throws Exception {
        // 10 connections x 4 s each: 8 rounds fit in 30 s -> 80 succeed, 20 wait 30 s and fail.
        SaleNight.Result r = SaleNight.run(buggy, 100, 1_000);

        assertThat(r.ok()).isEqualTo(80);
        assertThat(r.failed()).isEqualTo(20);
        assertThat(r.firstError()).containsPattern("Connection is not available, request timed out after 30\\d{3}ms");
    }

    @Test
    void slowCallOutsideTransactionServesEveryone() throws Exception {
        SaleNight.Result r = SaleNight.run(fixed, 100, 2_000);

        assertThat(r.ok()).isEqualTo(100);
        assertThat(r.failed()).isZero();
    }
}

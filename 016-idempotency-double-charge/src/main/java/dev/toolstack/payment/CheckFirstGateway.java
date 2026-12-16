package dev.toolstack.payment;

import java.math.BigDecimal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * The tempting half-fix: send a key, and have the server SELECT for it before charging.
 * Works when retries come one after another. Fails when the retry arrives while the first request is still running:
 * both SELECTs see "no charge yet", both INSERT.
 */
@Component
public class CheckFirstGateway {
    private final JdbcTemplate jdbc;

    public CheckFirstGateway(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void charge(String idempotencyKey, long orderId, BigDecimal amount) {
        int seen = jdbc.queryForObject("SELECT COUNT(*) FROM charges_check_first WHERE idempotency_key = ?",
            Integer.class, idempotencyKey);
        if (seen > 0) {
            return;                                   // "already charged"
        }
        callCardNetwork();                            // ~200 ms: the retry's SELECT runs right here and also sees 0
        jdbc.update("INSERT INTO charges_check_first (order_id, amount, idempotency_key) VALUES (?, ?, ?)",
            orderId, amount, idempotencyKey);         // BUG: check-then-act race, nothing stops the second INSERT
    }

    public int chargesFor(long orderId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM charges_check_first WHERE order_id = ?", Integer.class, orderId);
    }

    private static void callCardNetwork() {
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

package dev.toolstack.payment;

import java.math.BigDecimal;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Stands in for the bank / payment provider.
 * dropNextReply() simulates the incident: the charge is saved, then the network drops the reply,
 * so the client gets a timeout for a payment that actually went through.
 */
@Component
public class PaymentGateway {
    private final JdbcTemplate jdbc;
    private volatile boolean dropNextReply;

    public PaymentGateway(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void dropNextReply() {
        dropNextReply = true;
    }

    /** No idempotency key: every call is a new charge. */
    public void charge(long orderId, BigDecimal amount) {
        jdbc.update("INSERT INTO charges (order_id, amount) VALUES (?, ?)", orderId, amount);
        maybeLoseReply();
    }

    /** With an idempotency key: the same key can only ever create one charge. */
    public void charge(String idempotencyKey, long orderId, BigDecimal amount) {
        try {
            jdbc.update("INSERT INTO charges (order_id, amount, idempotency_key) VALUES (?, ?, ?)",
                orderId, amount, idempotencyKey);
        } catch (DuplicateKeyException alreadyCharged) {
            return;                                   // retry of a charge we already made: reply OK, charge nothing
        }
        maybeLoseReply();
    }

    public int chargesFor(long orderId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM charges WHERE order_id = ?", Integer.class, orderId);
    }

    public BigDecimal totalCharged(long orderId) {
        return jdbc.queryForObject("SELECT COALESCE(SUM(amount), 0) FROM charges WHERE order_id = ?",
            BigDecimal.class, orderId);
    }

    /** The charges table, printed like a SQL client would show it. */
    public void printCharges(long orderId) {
        System.out.println("SELECT id, order_id, amount, idempotency_key FROM charges WHERE order_id = " + orderId + ";");
        jdbc.query("SELECT id, order_id, amount, idempotency_key FROM charges WHERE order_id = ? ORDER BY id",
            rs -> {
                String key = rs.getString(4);
                System.out.printf("  id=%d  order=%d  amount=%s  key=%s%n", rs.getLong(1), rs.getLong(2),
                    rs.getBigDecimal(3), key == null ? "NULL" : key.substring(0, 8));
            }, orderId);
    }

    private void maybeLoseReply() {
        if (dropNextReply) {
            dropNextReply = false;
            throw new GatewayTimeoutException();      // the money moved, the reply didn't
        }
    }
}

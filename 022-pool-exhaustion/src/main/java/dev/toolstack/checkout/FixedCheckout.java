package dev.toolstack.checkout;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/** The fix: the slow call runs OUTSIDE any transaction. A connection is held only for each short write. */
@Service
public class FixedCheckout implements Checkout {
    private final JdbcTemplate db;
    private final PaymentApi payments;
    private final TransactionTemplate tx;

    public FixedCheckout(JdbcTemplate db, PaymentApi payments, TransactionTemplate tx) {
        this.db = db;
        this.payments = payments;
        this.tx = tx;
    }

    public void placeOrder(long orderId) {
        tx.executeWithoutResult(s -> db.update("insert into orders (id, status) values (?, 'PENDING')", orderId));
        payments.charge(orderId);   // no connection held while we wait
        tx.executeWithoutResult(s -> db.update("update orders set status = 'PAID' where id = ?", orderId));
    }
}

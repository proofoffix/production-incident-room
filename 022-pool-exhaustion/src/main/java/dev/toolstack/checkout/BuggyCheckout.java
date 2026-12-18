package dev.toolstack.checkout;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The incident: the slow payment call runs INSIDE the transaction, so each request holds a DB connection for 4 s doing nothing. */
@Service
public class BuggyCheckout implements Checkout {
    private final JdbcTemplate db;
    private final PaymentApi payments;

    public BuggyCheckout(JdbcTemplate db, PaymentApi payments) {
        this.db = db;
        this.payments = payments;
    }

    @Transactional   // a DB connection is taken from the pool HERE...
    public void placeOrder(long orderId) {
        db.update("insert into orders (id, status) values (?, 'PENDING')", orderId);
        payments.charge(orderId);   // BUG: 4 s remote call while holding the connection
        db.update("update orders set status = 'PAID' where id = ?", orderId);
    }   // ...and only given back here
}

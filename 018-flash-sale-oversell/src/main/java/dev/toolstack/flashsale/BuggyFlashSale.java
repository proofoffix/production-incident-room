package dev.toolstack.flashsale;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** The incident: check the stock in Java, then decrement it. 130 buyers all read "100", all pass the check, all decrement. */
@Service
public class BuggyFlashSale {
    private final JdbcTemplate jdbc;

    public BuggyFlashSale(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean buy(long productId, int buyer) {
        int stock = jdbc.queryForObject("SELECT stock FROM products WHERE id = ?", Integer.class, productId);
        if (stock <= 0) {
            return false;                                     // "sold out"
        }
        FlashSaleRunner.paymentCheck();                       // ~200 ms: every other buyer reads the same stock meanwhile
        jdbc.update("UPDATE products SET stock = stock - 1 WHERE id = ?", productId);   // BUG: the check above is already stale
        jdbc.update("INSERT INTO orders (product_id, buyer) VALUES (?, ?)", productId, buyer);
        return true;
    }
}

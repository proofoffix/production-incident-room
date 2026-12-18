package dev.toolstack.flashsale;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The fix: let the database check and decrement in ONE atomic statement. */
@Service
public class FixedFlashSale {
    private final JdbcTemplate jdbc;

    public FixedFlashSale(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public boolean buy(long productId, int buyer) {
        FlashSaleRunner.paymentCheck();                       // same slow step, no longer dangerous
        int updated = jdbc.update(
            "UPDATE products SET stock = stock - 1 WHERE id = ? AND stock > 0", productId);
        if (updated == 0) {
            return false;                                     // sold out: the row didn't match
        }
        jdbc.update("INSERT INTO orders (product_id, buyer) VALUES (?, ?)", productId, buyer);
        return true;
    }
}

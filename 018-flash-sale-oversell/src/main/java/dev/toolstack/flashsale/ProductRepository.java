package dev.toolstack.flashsale;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Production-style naming of the same fix: the database checks and decrements in ONE statement. */
@Repository
public class ProductRepository {
    private final JdbcTemplate jdbc;

    public ProductRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** @return 1 = this buyer got the phone, 0 = sold out (the WHERE clause did not match). */
    public int decrementStockIfAvailable(long productId) {
        return jdbc.update("UPDATE products SET stock = stock - 1 WHERE id = ? AND stock > 0", productId);
    }

    public void saveOrder(long productId, int buyer) {
        jdbc.update("INSERT INTO orders (product_id, buyer) VALUES (?, ?)", productId, buyer);
    }
}

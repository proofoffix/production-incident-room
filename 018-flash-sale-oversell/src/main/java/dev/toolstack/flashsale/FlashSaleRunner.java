package dev.toolstack.flashsale;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntPredicate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** 10:00:00 AM: N buyers press "Buy" at the same instant. */
@Component
public class FlashSaleRunner {
    public static final long PHONE = 1;
    private final JdbcTemplate jdbc;

    public FlashSaleRunner(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record Result(int stockAtStart, int buyers, int ordersCreated, int stockLeft) { }

    public Result run(int stock, int buyers, IntPredicate buy) throws Exception {
        jdbc.update("DELETE FROM orders");
        jdbc.update("MERGE INTO products (id, name, stock) KEY (id) VALUES (?, 'Phone X', ?)", PHONE, stock);

        CountDownLatch go = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(buyers)) {
            for (int i = 1; i <= buyers; i++) {
                int buyer = i;
                results.add(pool.submit(() -> {
                    go.await();
                    return buy.test(buyer);
                }));
            }
            go.countDown();                                   // sale opens
            for (Future<Boolean> r : results) {
                r.get();
            }
        }
        int orders = jdbc.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);
        int left = jdbc.queryForObject("SELECT stock FROM products WHERE id = ?", Integer.class, PHONE);
        return new Result(stock, buyers, orders, left);
    }

    static void paymentCheck() {
        try {
            Thread.sleep(200);   // simulated payment authorisation between the stock check and the update
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

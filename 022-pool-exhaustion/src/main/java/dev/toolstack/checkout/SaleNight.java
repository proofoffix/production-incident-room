package dev.toolstack.checkout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

/** Fires N checkout requests at the same moment and counts how many succeed or time out waiting for a connection. */
public final class SaleNight {
    public record Result(int requests, int ok, int failed, String firstError, double seconds) {}

    private SaleNight() {}

    public static Result run(Checkout checkout, int requests, long firstOrderId) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        AtomicReference<String> firstError = new AtomicReference<>();
        List<Future<Boolean>> results = new ArrayList<>();
        long t0;
        try (ExecutorService pool = Executors.newFixedThreadPool(requests)) {
            for (int i = 0; i < requests; i++) {
                long id = firstOrderId + i;
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        checkout.placeOrder(id);
                        return true;
                    } catch (RuntimeException e) {
                        Throwable root = e;
                        while (root.getCause() != null) root = root.getCause();
                        firstError.compareAndSet(null, root.getMessage());
                        return false;
                    }
                }));
            }
            t0 = System.nanoTime();
            start.countDown();
            int ok = 0;
            for (Future<Boolean> f : results) if (f.get()) ok++;
            double secs = (System.nanoTime() - t0) / 1e9;
            return new Result(requests, ok, requests - ok, firstError.get(), secs);
        }
    }
}

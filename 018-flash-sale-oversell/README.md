# Incident 018 repro: 100 phones in stock, 130 people bought one

A minimal Spring Boot app (in-memory H2 database, nothing to install except Java 21).
Interview question: *"How do you stop a flash sale from overselling?"*

- `BuggyFlashSale`: `SELECT stock`, check `stock > 0` in Java, a ~200 ms payment check (simulated), then `UPDATE ... SET stock = stock - 1`.
  130 buyers press Buy at once; they all read 100 before anyone writes, so every check passes and every buyer decrements.
  Result: **130 orders confirmed, stock -30**.
- `FixedFlashSale`: `UPDATE products SET stock = stock - 1 WHERE id = ? AND stock > 0`.
  The database does the check and the decrement in one atomic statement. Rows updated = 0 means sold out.
  **Exactly 100 orders, 30 buyers get "sold out", stock 0.**
- `FlashSaleService` + `ProductRepository.decrementStockIfAvailable(id)`: the same fix with production-style names, which is
  what a `BuyController` would call. `decrementStockIfAvailable` runs the conditional UPDATE and returns rows updated: 1 = yours, 0 = sold out.
- `FlashSaleRunner`: the deterministic concurrent harness. It starts 130 threads behind one `CountDownLatch`, so they all press "Buy" at the same instant.
- `OversellTest` (4 tests): buggy = 130 orders and stock -30; fixed = 100 orders, 30 rejected, stock 0; `FlashSaleService` = the same;
  guardrail = the buggy code with `CHECK (stock >= 0)` added: the database refuses the 30 extra decrements, so it fails loudly instead of going negative.

Run the tests:

    ./mvnw test        (macOS / Linux)
    mvnw.cmd test      (Windows)

Expected: `Tests run: 4, Failures: 0, Errors: 0`, and the guardrail test prints `GUARDRAIL: 100 ORDERS, 30 LOUD FAILURES, STOCK: 0`.

## Actual output (Java 21, Spring Boot 3.5.8, 2026-12-18; same result in 3 of 3 runs)

    BUG: 130 ORDERS CONFIRMED. WE HAD 100 PHONES.
    STOCK: -30

    FIXED: 100 ORDERS CONFIRMED, 30 GOT 'SOLD OUT'
    STOCK: 0

    GUARDRAIL: 100 ORDERS, 30 LOUD FAILURES, STOCK: 0      (buggy code + CHECK (stock >= 0), 2026-12-19)

### Why the result is the same every run
In this repro, all 130 attempts read the stock and pass the Java `stock > 0` check before any of them writes, because the
simulated 200 ms payment check sits between the check and the update, and 130 reads finish long before that. Every buyer then
runs the relative decrement `stock = stock - 1`, so stock goes 100 → -30.
This is a property of this harness, not a law: a real flash sale does not always oversell by exactly 30. In production the
gap is shorter and the timing random, so the oversell is some random number, often zero in tests. That is what makes it dangerous.
A variant that writes back `SET stock = ?` (the value it read) loses updates instead: 130 orders and the stock still shows phones left.

Other correct fixes: optimistic locking (`version` column, `@Version` in JPA) with retry, or `SELECT ... FOR UPDATE`.
The atomic conditional UPDATE is the simplest and the fastest for a single counter.

# Incident 022 repro: app up, DB up, still timeout (connection pool exhausted)

A minimal Spring Boot + JDBC app (in-memory H2 database, nothing to install except Java 21).
Interview question: *"Your app and database are both up, but requests time out waiting for a connection. Why?"*

- HikariCP left at its **defaults**: `maximumPoolSize = 10`, `connectionTimeout = 30000 ms` (the test asserts both).
- `PaymentApi` stands in for a slow external payment API: every charge takes **4 s** (simulated with a sleep, so the run is repeatable).
- `BuggyCheckout`: `@Transactional` method that inserts the order, **calls the payment API inside the transaction**, then updates it.
  The connection is taken when the transaction starts and held for the whole 4 s, doing nothing.
- `FixedCheckout`: two short transactions (insert, update); the payment call runs **outside** them, so no connection is held while waiting.
- `SaleNight`: fires **100 checkouts at the same moment** and counts successes and timeouts.

## Actual output (Java 21, Spring Boot 3.5.8, 2026-12-18)

    Pool: maximumPoolSize=10, connectionTimeout=30000 ms
    ERROR: HikariPool-1 - Connection is not available, request timed out after 30021ms (total=10, active=10, idle=0, waiting=0)
      BUG: 100 CHECKOUTS -> 80 OK, 20 TIMED OUT
      (pool of 10, each connection held 4 s, 32.4 s total)

      FIXED: 100 CHECKOUTS -> 100 OK, 0 TIMED OUT
      (same pool of 10, 4.3 s total)

Why exactly 80: 10 connections × 4 s each = 10 checkouts every 4 s. Rounds start at 0, 4, 8 … 28 s, so 8 rounds (80 checkouts)
get a connection inside the 30 s timeout. The other 20 are still waiting at 30 s and fail. A bigger pool only moves the cliff;
the fix is to stop holding a connection while you wait on the network.

Run the tests (about 1-1.5 min, most of it is the 30 s timeout):

    ./mvnw test        (macOS / Linux)
    mvnw.cmd test      (Windows)

See it in the console: run `RunBuggy` (waits ~32 s, then the `BUG: 100 CHECKOUTS -> 80 OK, 20 TIMED OUT` banner), then `RunFixed`.

How to spot it in production: Hikari's pool metrics (`hikaricp_connections_active` at max, `hikaricp_connections_pending` > 0)
while the database itself is idle; `leakDetectionThreshold` logs where a connection was held too long.

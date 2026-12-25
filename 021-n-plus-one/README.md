# Incident 021 repro: one API call, 501 SQL queries (the N+1 problem)

A minimal Spring Boot + Spring Data JPA app (in-memory H2 database, nothing to install except Java 21).
Interview question: *"What is the N+1 problem, and how do you fix it?"*

- 500 orders with 2 items each (`data.sql`). `PurchaseOrder.items` is a LAZY `@OneToMany`, the JPA default.
- `BuggyOrderSummary`: `findAll()` (1 query), then `order.getItems().size()` for each order. Every call loads that
  order's items with its own `SELECT`: **1 + 500 = 501 queries** for one page. Fast on your laptop with 5 rows, slow in production.
- `FixedOrderSummary`: `findAll()` (1 query), then `loadItems(orders)` (1 query for the items of all those orders):
  **1 + 1 = 2 queries**. The loop below it is unchanged, because Hibernate has already filled `order.getItems()`.
- `SqlCounter`: Hibernate statistics, so the number is measured, not guessed.
- `NPlusOneTest`: buggy = 501 queries, fixed = 2.

Run the tests:

    ./mvnw test        (macOS / Linux)
    mvnw.cmd test      (Windows)

See it in the console: run `RunBuggy` (500 `select ... from order_items` lines fly past, then `BUG: 1 API CALL -> 501 SQL QUERIES`),
then `RunFixed`.

Other fixes: `@EntityGraph` or one `JOIN FETCH` query loads everything in 1 query, but don't combine it with pagination:
Hibernate then pages in memory. Or `@BatchSize` / `hibernate.default_batch_fetch_size` (turns 500 queries into a few).
How to spot it: turn on SQL logging or Hibernate statistics in tests and assert the query count, like this repro does.

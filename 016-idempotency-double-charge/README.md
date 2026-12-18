# Incident 016 repro: the payment retry that charged twice

Watch LF02: [Idempotency Explained: Why a Payment Retry Charged ₹9,600](https://youtu.be/VPKpueZGn70)

A minimal Spring Boot app (in-memory H2 database, nothing to install except Java 21).
Interview question: *"What is idempotency, and why does a retried payment charge the customer twice?"*

- `PaymentGateway`: stands in for the bank. `dropNextReply()` simulates the incident: the charge is saved,
  then the reply is lost, so the client sees `Read timed out` for a payment that went through.
- `BuggyCheckout`: retries on timeout. Each retry is a new charge, so the customer pays twice.
- `FixedCheckout`: creates one idempotency key per checkout, before the retry loop, and sends it on every attempt.
  The gateway stores the key in a `UNIQUE` column, so the second attempt finds the first charge and charges nothing.
- `DoubleChargeTest`: buggy = 2 charges (Rs 9,600), fixed = 1 charge (Rs 4,800).
- `CheckFirstGateway` + `CheckFirstRaceTest`: the tempting half-fix, "SELECT for the key, INSERT if missing".
  When the retry arrives while the first request is still running, both SELECTs see nothing and both INSERT: 2 charges.
  The `UNIQUE` constraint is what makes it safe, because the database lets only one row with that key in.
  Run `RunCheckFirstRace` to see it.

Run the tests:

    ./mvnw test        (macOS / Linux)
    mvnw.cmd test      (Windows)

See it in the console: run `RunBuggy` (prints `BUG: ORDER #1042 CHARGED 2 TIMES`), then `RunFixed`.

The rule: a timeout does not mean "failed", it means "unknown". Only retry a write if the server can recognise the retry.
Stripe, Adyen and most payment APIs accept an `Idempotency-Key` header for exactly this reason.

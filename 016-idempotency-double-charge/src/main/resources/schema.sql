CREATE TABLE charges (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id        BIGINT        NOT NULL,
  amount          DECIMAL(10,2) NOT NULL,
  idempotency_key VARCHAR(64)   UNIQUE      -- NULL for the buggy client; H2 allows many NULLs
);

-- Same table WITHOUT the UNIQUE constraint: the "just check first" approach
CREATE TABLE charges_check_first (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id        BIGINT        NOT NULL,
  amount          DECIMAL(10,2) NOT NULL,
  idempotency_key VARCHAR(64)
);

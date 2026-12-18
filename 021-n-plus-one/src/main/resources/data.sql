-- 500 orders, 2 items each (H2's SYSTEM_RANGE generates the rows)
INSERT INTO orders (id, customer) SELECT X, 'customer-' || X FROM SYSTEM_RANGE(1, 500);
INSERT INTO order_items (id, order_id, product) SELECT X, ((X - 1) / 2) + 1, 'product-' || X FROM SYSTEM_RANGE(1, 1000);

-- src/test/resources/init.sql
CREATE TABLE customers (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255)
);

CREATE TABLE products (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    price DECIMAL(10, 2)
);

CREATE TABLE orders (
    id SERIAL PRIMARY KEY,
    quantity DECIMAL(10, 2)
);

-- Insert valid and invalid data
-- Customers: one valid, one invalid (NULL email)
INSERT INTO customers (email) VALUES ('valid@example.com');
INSERT INTO customers (email) VALUES (NULL);

-- Products: one valid, one invalid (negative price)
INSERT INTO products (name, price) VALUES ('Valid Product', 10.50);
INSERT INTO products (name, price) VALUES ('Invalid Product', -5.00);

-- Orders: valid, invalid min (0), invalid max (1500)
INSERT INTO orders (quantity) VALUES (50.0);
INSERT INTO orders (quantity) VALUES (0.5);
INSERT INTO orders (quantity) VALUES (1500.0);

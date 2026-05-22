CREATE TABLE large_customers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    score DECIMAL(10, 2)
);

INSERT INTO large_customers (name, score)
SELECT 'Customer ' || i, 
       CASE WHEN i <= 9000 THEN 50.0 ELSE -1.0 END
FROM generate_series(1, 10000) as i;

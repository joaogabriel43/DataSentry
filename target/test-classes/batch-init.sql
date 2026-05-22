CREATE TABLE large_customers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    score DECIMAL(10, 2)
);

INSERT INTO large_customers (name, score)
SELECT 'Customer ' || i, 
       CASE WHEN i <= 9000 THEN 50.0 ELSE -1.0 END
FROM generate_series(1, 10000) as i;

CREATE TABLE sensor_data (
    id SERIAL PRIMARY KEY,
    device_id VARCHAR(50),
    temperature DECIMAL(10, 2),
    reading_date TIMESTAMP WITH TIME ZONE
);

INSERT INTO sensor_data (device_id, temperature, reading_date)
SELECT 'DEV-001', 25.0, NOW() - (i * INTERVAL '1 day')
FROM generate_series(1, 10) as i;

INSERT INTO sensor_data (device_id, temperature, reading_date) VALUES ('DEV-001', 999.0, NOW());
INSERT INTO sensor_data (device_id, temperature, reading_date) VALUES ('invalid_format', 25.0, NOW());

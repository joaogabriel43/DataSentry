CREATE TABLE validation_runs (
    id BIGSERIAL PRIMARY KEY,
    table_name VARCHAR(255) NOT NULL,
    rule_type VARCHAR(50) NOT NULL,
    column_name VARCHAR(255) NOT NULL,
    severity VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    finished_at TIMESTAMP WITH TIME ZONE,
    total_checked BIGINT DEFAULT 0,
    total_violations BIGINT DEFAULT 0
);

CREATE INDEX idx_validation_runs_retention ON validation_runs(table_name, started_at);

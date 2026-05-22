CREATE TABLE validation_violations (
    id BIGSERIAL PRIMARY KEY,
    run_id BIGINT NOT NULL,
    primary_key_value VARCHAR(255),
    violated_value TEXT,
    detected_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_validation_violations_run FOREIGN KEY (run_id) REFERENCES validation_runs(id) ON DELETE CASCADE
);

CREATE INDEX idx_validation_violations_run_id ON validation_violations(run_id);

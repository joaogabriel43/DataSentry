package com.datasentry.infrastructure.persistence;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "validation_violations")
public class ValidationViolation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "run_id", nullable = false)
    private Long runId;

    @Column(name = "primary_key_value")
    private String primaryKeyValue;

    @Column(name = "violated_value", columnDefinition = "TEXT")
    private String violatedValue;

    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt;

    public ValidationViolation() {}

    public ValidationViolation(Long runId, String primaryKeyValue, String violatedValue, Instant detectedAt) {
        this.runId = runId;
        this.primaryKeyValue = primaryKeyValue;
        this.violatedValue = violatedValue;
        this.detectedAt = detectedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getRunId() {
        return runId;
    }

    public String getPrimaryKeyValue() {
        return primaryKeyValue;
    }

    public String getViolatedValue() {
        return violatedValue;
    }

    public Instant getDetectedAt() {
        return detectedAt;
    }
}

package com.datasentry.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "validation_runs")
public class ValidationRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tableName;
    private String ruleType;
    private String columnName;
    private String severity;
    private String status;
    private Instant startedAt;
    private Instant finishedAt;
    private Long totalChecked;
    private Long totalViolations;

    public ValidationRun() {
    }

    public ValidationRun(String tableName, String ruleType, String columnName, String severity, String status, Instant startedAt) {
        this.tableName = tableName;
        this.ruleType = ruleType;
        this.columnName = columnName;
        this.severity = severity;
        this.status = status;
        this.startedAt = startedAt;
        this.totalChecked = 0L;
        this.totalViolations = 0L;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getRuleType() {
        return ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }

    public String getColumnName() {
        return columnName;
    }

    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }

    public Long getTotalChecked() {
        return totalChecked;
    }

    public void setTotalChecked(Long totalChecked) {
        this.totalChecked = totalChecked;
    }

    public Long getTotalViolations() {
        return totalViolations;
    }

    public void setTotalViolations(Long totalViolations) {
        this.totalViolations = totalViolations;
    }
}

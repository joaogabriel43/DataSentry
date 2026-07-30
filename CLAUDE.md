# DataSentry Guidelines & Documentation

## Overview
DataSentry aims to be a lightweight, domain-driven data quality engine for PostgreSQL. It evaluates declarative rules defined in a DSL (YAML) and generates corresponding dynamic SQL validations.

## Stack
- Java 21, Spring Boot 3.2, Spring Batch 5, PostgreSQL, SnakeYAML, Flyway
- Architecture: Clean Architecture

## Architecture Decision Records (ADRs)

### ADR-001: Clean Architecture
**Context**: We need a decoupled system where core logic is independent of frameworks (like Spring) or databases (like PostgreSQL).
**Decision**: Use Clean Architecture. Strict rules apply:
- `domain`: Core Java records and interfaces (Ports). No Spring dependencies.
- `application`: Business use cases and orchestration.
- `infrastructure`: Concrete implementations of ports (e.g., JDBC execution, YAML parsing).
- `presentation`: API or CLI interfaces.
**Status**: Accepted. Inviolable.

### ADR-002: YAML vs UI for Rule Definition
**Context**: How do users define data quality rules?
**Decision**: Start with a YAML-based DSL for fast iteration and DevOps integrations. UI might be added later but is not a priority.
**Status**: Accepted.

### ADR-003: JdbcTemplate vs JPA for Validation Engine
**Context**: How should the engine execute dynamic queries on arbitrary tables?
**Decision**: Use `JdbcTemplate` for the validation engine. JPA is intended for mapped entities, while DataSentry needs to query arbitrary tables and columns specified in the DSL dynamically. JPA can be used later for configuration/history tables, but the core engine MUST use JDBC.
**Status**: Accepted.

### ADR-004: Spring Batch Job per Execution, Step per Rule
**Context**: How should we scale validation across large datasets?
**Decision**: Use Spring Batch 5. Instead of running a single massive job, we launch one Job execution per `ValidationRule`. This allows Spring Batch to generate a dynamic `JdbcPagingItemReader` tailored to the specific target table without running into memory limits. Violations are written to the database using `JdbcBatchItemWriter` for optimal insert performance, bypassing JPA's 1st-level cache entirely to prevent OOM errors.
**Status**: Accepted.

### ADR-005: Z-Score for Statistical Anomaly Detection
**Context**: We need to detect statistical outliers dynamically. Should we use a complex library (like IQR bounds) or standard deviations?
**Decision**: We implement standard Z-score (`mean` and `stddev`) executed over a configurable `windowDays` (via `dateColumn`). This keeps the infrastructure lightweight (using pure SQL aggregation in `StepExecutionListener`) and memory efficient.
**Status**: Accepted.

### ADR-006: NotifyFlow Alerts with Resilience4j
**Context**: How to alert users when a validation run exceeds a threshold without crashing the batch job if the alert service goes down?
**Decision**: Use an `AlertingService` paired with a `NotificationPort`. The adapter (`NotifyFlowAdapter`) is annotated with Resilience4j `@Retry` and `fallbackMethod`. If the API fails 3 times, the fallback logs the error locally, ensuring the Job completes successfully.
**Status**: Accepted.

### ADR-007: Practical CQRS for Validation Violations
**Context**: We need to paginate and present violations to the user via a REST API, but we write violations natively via `JdbcBatchItemWriter` for extreme bulk insert performance.
**Decision**: Implement a practical CQRS approach. The Write side (Command) strictly uses JDBC batches to bypass the Hibernate Persistence Context (avoiding OOM and flush overheads). The Read side (Query) maps `ValidationViolation` as a pure JPA `@Entity`, giving us native integration with Spring Data's `Pageable` and seamless pagination on the presentation layer.
**Status**: Accepted.

## Known Errors & Tech Debt
- **HTTP Timeout on `/admin/validations/run`**: Currently, the REST endpoint invokes `ValidationService.validate()` which launches batch jobs synchronously using the default `SyncTaskExecutor`. If there are many rules or millions of rows, this endpoint will timeout. *Tech Debt*: Refactor to launch jobs asynchronously and return HTTP 202 Accepted with a JobID.
- **SQL Injection Vulnerability in DSL**: Dynamically querying arbitrary tables introduces injection risks.
  - *Mitigation*: We implemented a strict regex whitelist (`^[a-zA-Z_][a-zA-Z0-9_]*$`) in `YamlRuleLoader`.

### ADR-008: PostgreSQL Range Partitioning for Validation Violations
**Context**: As DataSentry scales, the alidation_violations table will grow massive, leading to slow inserts, bloated indexes, and expensive historical data pruning.
**Decision**: Implement PostgreSQL declarative RANGE partitioning keyed by detected_at. The primary key uses a composite (id, detected_at) to satisfy PostgreSQL partition requirements. This ensures rapid bulk inserts and allows efficient table drops for data retention policies without heavy DELETE operations.
**Status**: Accepted.

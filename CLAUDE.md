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

## Known Errors & Workarounds
- **No Testcontainers Engine Found**: Ensure Docker daemon is running locally before executing `./mvnw test`.
- **Flyway Missing Beans**: Currently, Flyway migrations are skipped (YAGNI). If you face `DataSource` schema errors in tests, rely on the `init.sql` executed via Testcontainers rather than Flyway.

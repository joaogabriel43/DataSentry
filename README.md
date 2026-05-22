# DataSentry

## Overview
DataSentry is a data quality validation tool designed for PostgreSQL databases. It parses validation rules defined in YAML and executes them against your database using a dynamic JDBC engine, ensuring data integrity without needing heavy ETL pipelines.

## Tech Stack
- **Java 21**
- **Spring Boot 3.2**
- **Spring Batch 5** (planned)
- **PostgreSQL**
- **SnakeYAML** (YAML parsing)
- **Flyway** (Migrations)
- **Testcontainers & jqwik** (Testing)

## Architecture
This project follows strictly **Clean Architecture**, with layers separated into:
- Domain (Models and Ports)
- Application (Services)
- Infrastructure (Persistence, Parsing, etc.)
- Presentation (Controllers - N/A for Sprint 1)

## Getting Started
### Prerequisites
- Java 21
- Maven
- Docker (for Testcontainers during tests)

### Build & Test
```bash
./mvnw clean test
```

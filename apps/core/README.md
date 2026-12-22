# Core API (`/apps/core`)

Java Spring Boot backend handling REST APIs, GitHub webhook verification, authentication, configuration persistence, and telemetry.

## Prerequisites

- **Java** 21+ (JDK)
- **Maven** (or use the included `./mvnw` wrapper)

## Environment Variables

Currently, no environment variables are required to start the service in walking-skeleton mode.
When running via Docker Compose or locally with database integration, shared variables are read from the root `.env` file (`CORE_PORT`, `POSTGRES_*`, `GITHUB_*`).

## Getting Started

```bash
# Run locally
./mvnw spring-boot:run

# Build the JAR package
./mvnw clean package -DskipTests
```

Health check endpoint: `GET http://localhost:8080/health`

## Project Structure

```text
src/main/java/cz/zakharchenkoartem/revgate/
├── configuration/    # Application and framework configuration
├── controllers/      # REST API controllers (includes HealthController)
├── dto/              # REST API dtos
├── exceptions/       # Custom exceptions and global exception handlers
├── models/           # Entities and data models
├── repositories/     # Database repositories (Spring Data JPA)
├── security/         # Authentication, authorization, and webhook verification
├── services/         # Business logic layer
└── Application.java  # Spring Boot entry point
src/main/resources/
└── application.yml   # Application configuration
```

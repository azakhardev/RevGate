# Core API (`/apps/core`)

Java Spring Boot backend handling REST APIs, GitHub webhook verification, authentication, configuration persistence, and telemetry.

## Prerequisites

- **Java** 21+ (JDK)
- **Maven** (or use the included `./mvnw` wrapper)

## Environment Variables

No environment variables are required to start the service; the defaults expect PostgreSQL and Redis on `localhost`.

| How `core` runs          | File to configure                                        |
| :----------------------- | :------------------------------------------------------- |
| Locally (`./mvnw`)       | `apps/core/.env`, copied from `apps/core/.env.example`   |
| Docker Compose           | Root `.env`, copied from the root `.env.example`         |

Values are intentionally duplicated between the two files. If you use both ways of running `core`, set them in both.

### GitHub App

GitHub login and pull request reviews require your own GitHub App. Register it by following [`docs/github-app-setup.md`](../../docs/github-app-setup.md) and put the credentials in the file from the table above.

`GITHUB_PRIVATE_KEY_PATH` is the path to the `.pem` on your machine in both files. Docker Compose mounts that file read-only into the container.

### Login

| Variable               | Purpose                                                                            |
| :--------------------- | :--------------------------------------------------------------------------------- |
| `JWT_SECRET`           | Signs session cookies and encrypts stored GitHub tokens (min. 32 characters). If empty, sessions end on every restart |
| `WEB_URL`              | Web app address users return to after login                                        |
| `INITIAL_SUPER_ADMINS` | GitHub IDs or logins that become `SUPER_ADMIN` on first login                      |

- Start: `GET /oauth2/authorization/github`. Current user: `GET /api/auth/me`. Logout on all devices: `POST /api/auth/logout`.
- Repositories of the current user: `GET /api/github/repos`.
- User administration (`SUPER_ADMIN` only): `GET /api/users`, `PATCH /api/users/{id}/role`, `PATCH /api/users/{id}/status`.
- `POST`, `PUT`, `PATCH` and `DELETE` requests must send the `XSRF-TOKEN` cookie value in the `X-XSRF-TOKEN` header.
- Errors have the form `{"code": "...", "message": "..."}`; the codes are listed in `exceptions/ErrorCode.java`.

See [`docs/authentication.md`](../../docs/authentication.md) for sequence diagrams of the whole flow and [ADR 006](../../docs/decisions/006-cookie-session-authentication.md) and [ADR 007](../../docs/decisions/007-encrypted-github-user-tokens.md) for the design.

## Getting Started

```bash
# Run locally
./mvnw spring-boot:run

# Build the JAR package
./mvnw clean package -DskipTests
```

Health check endpoint: `GET http://localhost:8080/api/health`

Version endpoint: `GET http://localhost:8080/api/version` (version from `pom.xml`)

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
├── db/migration/     # Flyway migrations
└── application.yaml  # Application configuration
```

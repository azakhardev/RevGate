# RevGate

An open-source, self-hosted platform for automated LLM-powered pull request reviews with a centralized web dashboard.

## Monorepo Structure

- `/apps/web` – React + TypeScript frontend (Vite) for managing repositories, review rules, and telemetry.
- `/apps/core` – Java Spring Boot backend (REST API, webhook verification, configuration management).
- `/apps/worker` – Node.js + TypeScript service for asynchronous AI code review processing.

## Quick Start

Try RevGate with pre-built images (requires Docker):

```bash
git clone https://github.com/azakhardev/RevGate.git
cd RevGate
cp .env.example .env
docker compose -f docker-compose.prod.yml up -d
```

Open the dashboard at `http://localhost:5173`. The core health check is at `http://localhost:8080/api/health`.

The platform starts without a GitHub App, but GitHub login and pull request reviews need one. There is no shared default app, because its private key would have to be public.

### Connect GitHub

Each RevGate instance uses its own private GitHub App:

1. Register an app and install it on your repositories by following [`docs/github-app-setup.md`](docs/github-app-setup.md).
2. Fill in `GITHUB_*` and `INITIAL_SUPER_ADMINS` in the root `.env`.
3. Run `docker compose -f docker-compose.prod.yml up -d` again to apply the changes.

## Local Development

### 1. Web (`/apps/web`)

```bash
cd apps/web
npm install

# Download latest openapi.json for developement if needed (Start the spring boot first)
curl http://localhost:8080/v3/api-docs -o ../../docs/openapi.json
npm run api:generate

npm run dev
# Build: npm run build

```

### 2. Core API (`/apps/core`)

```bash
cd apps/core
./mvnw spring-boot:run

# Build: ./mvnw clean package -DskipTests

```

### 3. AI Worker (`/apps/worker`)

```bash
cd apps/worker
npm install
npm run dev

# Build: npm run build

```

## Infrastructure Setup (PostgreSQL & Redis)

You can run the platform's infrastructure either **locally** on your machine or via **Docker Compose**.

### Option 1: Docker Compose (Recommended)

Run PostgreSQL and Redis in the background while developing the apps natively:

```bash
# Start only infrastructure (PostgreSQL & Redis)
docker compose up -d postgres redis

# Check container status
docker compose ps
```

To build and run the **entire platform** (`web`, `core`, `worker`, `postgres`, `redis`) in containers:

```bash
# Stop local PostgreSQL / Redis first if they occupy ports 5432 or 6379
docker compose up --build -d
#docker compose build --no-cache

# Stop containers
docker compose down
```

### Option 2: Local Prerequisites (Without Docker)

If you prefer running the infrastructure directly on your machine instead of using containers, make sure you have the following installed and running:

- **PostgreSQL 16+** listening on port `5432` (or update `POSTGRES_PORT` in `.env`).
- **Redis 7+** (or a compatible alternative such as **Memurai Developer** on Windows) listening on port `6379`.

_(Note: When switching from local services to Docker Compose, stop your local PostgreSQL and Redis services first to avoid port conflicts on `5432` and `6379`.)_

### Verify Services

```bash
# PostgreSQL (Docker)
docker compose exec postgres pg_isready -U postgres
# Redis (Docker)
docker compose exec redis redis-cli ping

# Local Redis (Linux/macOS/WSL)
redis-cli ping       # Expected output: PONG
# Local Redis (Windows - Memurai)
memurai-cli ping     # Expected output: PONG
```

### Running Pre-built Images from GHCR (No Local Build)

Pre-built Docker images are published to GitHub Container Registry (`ghcr.io/azakhardev/revgate-*`). To pull and run the latest versions without building locally:

```bash

# Pull the latest images and start the entire platform
docker compose -f docker-compose.prod.yml pull
docker compose -f docker-compose.prod.yml up -d

# Check container status
docker compose -f docker-compose.prod.yml ps

# Stop containers
docker compose -f docker-compose.prod.yml down
```

_(Note: Stop any local PostgreSQL or Redis services occupying ports `5432` or `6379` first.)_

## Environment Variables

RevGate keeps Docker Compose and local development configuration separate. Shared values are intentionally duplicated, so set them in each file you use:

1. **Root `.env` (Docker Compose only):** Copy `.env.example` to `.env` in the repository root. This is used by `docker-compose.yml` and `docker-compose.prod.yml` for shared infrastructure (`POSTGRES_*`, `REDIS_*`), exposed service ports, and runtime secrets (`GITHUB_*`, `OPENAI_API_KEY`).
2. **Per-app `.env` files (Local Development):** When running services natively outside of Docker, each app can use its own `.env` file copied from its local `.env.example`:
   - `apps/web/.env` — Public frontend variables (`VITE_*` only — **never store secrets here**)
   - `apps/core/.env` — Spring Boot API configuration (database, Redis, GitHub App & OAuth credentials)
   - `apps/worker/.env` — Node.js AI worker configuration (Redis, LLM API keys)

> **Security Note:** `.env` files are excluded from Git (`.gitignore`) and Docker build contexts (`.dockerignore`). Secrets are never baked into published GHCR images; they are injected strictly at runtime.

## GitHub Pages (Documentation)

- [`/api/`](https://azakhardev.github.io/RevGate/api/) — Core OpenAPI / Swagger UI (live, built from `docs/openapi.json`)
- [`/worker/`](https://azakhardev.github.io/RevGate/worker/) — _(Planned)_ AI Worker Redis queue & telemetry contracts
- [`/coverage/`](https://azakhardev.github.io/RevGate/coverage/) — _(Planned)_ Test coverage reports (JaCoCo & Vitest)

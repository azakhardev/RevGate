# AI Code Review Platform

An open-source, self-hosted platform for automated LLM-powered pull request reviews with a centralized web dashboard.

## Monorepo Structure

- `/apps/web` – React + TypeScript frontend (Vite) for managing repositories, review rules, and telemetry.
- `/apps/core` – Java Spring Boot backend (REST API, webhook verification, configuration management).
- `/apps/worker` – Node.js + TypeScript service for asynchronous AI code review processing.

## Local Development

### 1. Web (`/apps/web`)

```bash
cd apps/web
npm install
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

You can run PostgreSQL and Redis either via **Docker Compose** (recommended for quick onboarding) or as **locally installed services**.

### Option 1: Docker Compose (Recommended)

Start only the database and message broker in the background while developing apps natively:

```bash
# Start PostgreSQL and Redis
docker compose up -d postgres redis

# Check container health
docker compose ps

# Stop services
docker compose down
```

_(To run the entire platform including `web`, `core`, and `worker` in containers, run `docker compose up --build`.)_

### Option 2: Local Installation

- **PostgreSQL 16+:** Ensure it is running on port `5432` (or update `POSTGRES_PORT` in `.env`).
- **Redis 7+:**
  - **Windows (WSL2):** `sudo apt install redis-server && sudo service redis-server start`
  - **Windows (Native):** Install [Memurai Developer](https://www.memurai.com/) (`winget install Memurai.MemuraiDeveloper`)
  - **macOS:** `brew install redis && brew services start redis`
  - **Linux:** `sudo apt install redis-server && sudo systemctl enable --now redis-server`

### Verify Services

```bash
# PostgreSQL (Docker)
docker compose exec postgres pg_isready -U postgres
# Redis (Docker)
docker compose exec redis redis-cli ping

# Local Redis
redis-cli ping   # Expected output: PONG
```

## Environment Variables

Copy `.env.example` to `.env` in the repository root and fill in the required values before running services that require database or external API access.

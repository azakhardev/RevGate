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

## Environment Variables

Copy `.env.example` to `.env` in the repository root and fill in the required values before running services that require database or external API access.

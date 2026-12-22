# CLAUDE.md — RevGate

## Project Overview

RevGate is an open-source, self-hosted monorepo platform for automated LLM-powered pull request reviews with a centralized web dashboard.

- **Design principle:** Zero-footprint on target repositories (no workflow scripts inside reviewed repos; orchestrated centrally via GitHub App + webhooks).
- **Current focus:** Walking Skeleton / MVP. Keep solutions minimal and avoid speculative over-engineering.

## Architecture & Monorepo Boundaries

- `apps/web` — **React + TypeScript (Vite)**. Dashboard for repo config, rules, and telemetry.
  - _Constraint:_ Never place secrets or API keys in `apps/web/.env` (`VITE_*` variables are exposed to the browser).
- `apps/core` — **Java 21 + Spring Boot (Maven)**. REST API, GitHub OAuth/RBAC, HMAC webhook verification, config persistence (PostgreSQL), and job dispatching (Redis).
  - _Constraint:_ Do NOT call LLM providers or run heavy code-diff analysis directly in `core`; dispatch jobs asynchronously to `worker` via Redis.
- `apps/worker` — **Node.js + TypeScript**. Asynchronous job consumer, GitHub API client (Octokit), local secret sanitization (DLP filter), prompt assembly, LLM inference, and inline PR comment posting.
  - _Constraint:_ All LLM providers (OpenAI, Anthropic, Ollama) should follow an adapter pattern (`LlmProvider` interface).

## Common Commands

- **Web:** `cd apps/web && npm install && npm run dev` | Build: `npm run build`.
- **Core:** `cd apps/core && ./mvnw spring-boot:run` | Build: `./mvnw clean package -DskipTests`.
- **Worker:** `cd apps/worker && npm install && npm run dev` | Build: `npm run build`
- **Infra (Docker):** `docker compose up -d postgres redis`
- **Validate Compose:** `docker compose config && docker compose -f docker-compose.prod.yml config`

## Environment & Security Rules

- **Hybrid `.env` setup:** Root `.env` is used by `docker-compose.yml` and `docker-compose.prod.yml` (default DB: `rev_gate`). Optional per-app `.env` files exist for isolated local development and are mounted via `env_file` with `required: false`.
- **Never commit `.env` files** — update `.env.example` templates instead.
- **Docker images:** Never use `ARG` or `COPY .env` for secrets. All apps must keep `.dockerignore` excluding `.env`, `.env.*`, `node_modules`, `dist`, and `target`.
- **GitHub Actions:** Every workflow YAML must declare minimal explicit `permissions:` (e.g., `contents: read`).

## Coding & Git Conventions

- Use **Conventional Commits** (`feat:`, `fix:`, `chore:`, `docs:`).
- Keep code, comments, commit messages, and documentation in **English**.
- Refer to `ROADMAP.md` for feature prioritization (MoSCoW) before adding new features.

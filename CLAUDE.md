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

- **Web:** `cd apps/web && npm install && npm run dev` | Build: `npm run build` | Test: `npm test`.
- **Core:** `cd apps/core && ./mvnw spring-boot:run` | Build: `./mvnw clean package -DskipTests`.
- **Worker:** `cd apps/worker && npm install && npm run dev` | Build: `npm run build`
- **Infra (Docker):** `docker compose up -d postgres redis`
- **Validate Compose:** `docker compose config && docker compose -f docker-compose.prod.yml config`

## Environment & Security Rules

- **Hybrid `.env` setup:** Root `.env` is used by `docker-compose.yml` and `docker-compose.prod.yml` (default DB: `rev_gate`). Optional per-app `.env` files exist for isolated local development and are mounted via `env_file` with `required: false`.
- **Never commit `.env` files** — update `.env.example` templates instead.
- **Docker images:** Never use `ARG` or `COPY .env` for secrets. All apps must keep `.dockerignore` excluding `.env`, `.env.*`, `node_modules`, `dist`, and `target`.
- **GitHub Actions:** Every workflow YAML must declare minimal explicit `permissions:` (e.g., `contents: read`).

## Testing Strategy & Token Efficiency

- **Target coverage:** ~70–80% on business logic. Do NOT chase 100% coverage or write exhaustive edge-case suites.
- **What to test (priorities):**
  - `apps/core` (JUnit 5 + Mockito): Services, webhook HMAC verification, RBAC rules, DTO mapping, and validation. Skip trivial getters/records/boilerplate controllers.
  - `apps/worker` (Vitest): DLP sanitization, diff/context building, prompt assembly, two-stage comment filter, and Redis payload parsing. Mock Octokit & LLM calls.
  - `apps/web` (Vitest): Keep minimal — test only critical user flows, form validation, and complex helper functions. Mock core with `msw` (`src/test/server.ts`), not the API hooks. Do NOT snapshot-test static UI or design-system primitives.
- **Style:** Write concise, readable happy-path + key-failure tests. Group related cases with parameterized tests (`@ParameterizedTest` / `it.each`) instead of copy-pasting boilerplate.
- **Do NOT** generate tests automatically unless explicitly asked in the prompt.

## Documentation & Architectural Decisions (ADR)

`docs/` is the single source of truth for technical documentation (GitHub Wiki is only a readable mirror). Whenever a task introduces a new architectural decision, changes cross-service boundaries, modifies the DB hierarchy, or alters the worker pipeline:

1. **Create an ADR file** in `docs/decisions/NNN-short-kebab-title.md` (e.g., `001-redis-over-rabbitmq.md`) using this exact minimal format:
   - `# NNN: <Decision Title>`
   - **Status:** Accepted | Superseded
   - **Date:** YYYY-MM-DD
   - **Context:** 2–3 sentences describing the problem or constraint.
   - **Decision:** Clear statement of the chosen approach.
   - **Consequences:** Key trade-offs, pros, and cons.
2. **Update the affected living doc** in `docs/`:
   - Service boundaries / data flow / Mermaid diagram → `docs/architecture.md`
   - Login, sessions, GitHub user tokens, or user administration → `docs/authentication.md`
   - Tables, `JSONB` config hierarchy, or RBAC roles → `docs/database-and-config.md`
   - DLP, prompt assembly, LLM adapters, or filtering → `docs/worker-pipeline.md`
   - Research findings, study citations, or thesis rationale → `docs/research-foundations.md`
   - Core ↔ Redis ↔ Worker JSON job payloads → `docs/api-contract.md` _(create when E2/E3 begins)_
   - GitHub App permissions, webhook events, or local tunneling (`smee.io`/`ngrok`) → `docs/github-app-setup.md` _(create when E1/E2 begins)_
   - HMAC verification, 1h JIT tokens, or DLP redaction rules → `docs/security-and-dlp.md` _(create when E5 begins)_
3. **Style rules:** Write in concise, factual English. Prefer Markdown tables and short bullets over prose paragraphs. Keep changes proportional — never rewrite unrelated docs.

## API Contract & Tooling Workflow

- **Single Source of Truth:** `apps/core` generates OpenAPI docs via **Springdoc OpenAPI** (exported to `docs/openapi.json`).
- **DTO rule (Java):** Controllers must return named Java `record` DTOs (e.g., `HealthResponse`), never raw `Map<String, Object>`/`Map<String, String>`, so generated OpenAPI schemas stay clean.
- **Pagination (Java):** Paged endpoints return the shared `PageResponse<T>` (`items`, `page`, `totalPages`, `totalEntries`).
- **Errors (Java):** Throw an `ApiException` subclass with an `ErrorCode`; `GlobalExceptionHandler` builds the response. Every new `ErrorCode` needs a translation in `apps/web/src/i18n/locales/en.json`.
- **Database & Migrations:** PostgreSQL with **Flyway** (`db/migration/V*__*.sql`) and **Spring Data JPA** (`open-in-view: false`).
- **Auth & RBAC:** Built-in **Spring Security** (`SecurityFilterChain` + `@EnableMethodSecurity` / `@PreAuthorize`) with stateless JWT (`jjwt`).
- **Env loading (Spring):** Use native `spring.config.import` in `application.yaml` (`optional:file:../../.env[.properties],optional:file:.env[.properties]`). Do not add `spring-dotenv`.

## Coding & Git Conventions

- Use **Conventional Commits** (`feat:`, `fix:`, `chore:`, `docs:`).
- Keep code, comments, commit messages, and documentation in **English**.
- Refer to `ROADMAP.md` for feature prioritization (MoSCoW) before adding new features.

# System Architecture — RevGate

RevGate separates the **control plane** (configuration, auth, telemetry) from the **reviewed repositories** via a centralized GitHub App and webhooks,

## High-Level Data Flow

```mermaid
flowchart TD
    subgraph External ["External Services"]
        GH["GitHub API & Webhooks"]
        LLM["LLM Provider (OpenAI / Anthropic / Ollama)"]
        EXT_KB["External Context\n(Jira, Confluence, Docs)"]
    end

    subgraph Web ["apps/web — React Dashboard"]
        UI_Dash["Dashboard\n(Join: GH repos ∩ DB repos)"]
        UI_Config["Configuration & Templates\n(Global, Repository, Templates)"]
        UI_Stats["Telemetry & Metrics"]
    end

    subgraph Core ["apps/core — Spring Boot API"]
        BE_Auth["OAuth Login & RBAC"]
        BE_GH_Proxy["GitHub Repos Proxy\n(GET /api/github/repos)"]
        BE_Repo_API["Initialized Repos & Config API\n(GET/POST /api/repositories)"]
        BE_Webhook["Webhook Receiver\n(HMAC SHA-256)"]
        BE_Token["GitHub App Token Manager\n(1h JIT tokens)"]
        BE_Dispatch["Task Dispatcher (JSON)"]
        BE_Logger["Telemetry & Log Manager"]
        BE_DB[("PostgreSQL (JSONB)")]
    end

    subgraph Broker ["Message Broker"]
        MQ[("Redis Queue")]
    end

    subgraph Worker ["apps/worker — Node.js AI Worker"]
        W_Queue["Task Manager & Rate Limiter"]
        W_Context["Context Builder\n(Diff + .md index + rules)"]
        W_DLP["Local DLP Filter\n(Secrets / PII redaction)"]
        W_Inference["LLM Inference\n(Two-stage noise filtering)"]
        W_Action["Inline Suggestion Poster"]
        W_Reporter["Status & Telemetry Reporter"]
    end

    UI_Dash <--> BE_Auth
    UI_Dash --> BE_GH_Proxy
    UI_Dash <--> BE_Repo_API
    UI_Config <--> BE_Repo_API
    UI_Stats <--> BE_Logger

    BE_Auth -. "OAuth" .-> GH
    BE_GH_Proxy -. "App ∩ User" .-> GH
    BE_Auth <--> BE_DB
    BE_Repo_API <--> BE_DB

    GH -- "1. PR / Comment Event" --> BE_Webhook
    BE_Webhook -- "2. Active in DB?" --> BE_DB
    BE_Webhook -- "3. Valid Event + Config" --> BE_Dispatch
    BE_Dispatch -- "4. Save run" --> BE_DB
    BE_Dispatch -- "5. Enqueue JSON (no token)" --> MQ

    MQ -- "6. Dequeue" --> W_Queue
    W_Queue -- "7. Request JIT token" --> BE_Token
    BE_Token -. "1h Token" .-> GH
    W_Queue --> W_Context
    W_Context -. "Diff & .md" .-> GH
    W_Context -. "Optional MCP / Tools" .-> EXT_KB
    W_Context --> W_DLP
    W_DLP --> W_Inference
    W_Inference <--> LLM
    W_Inference --> W_Action
    W_Action -. "Inline Comments" .-> GH

    W_Queue -. "Status" .-> W_Reporter
    W_Inference -. "Tokens & Errors" .-> W_Reporter
    W_Action -. "Done + Metrics" .-> W_Reporter
    W_Reporter --> BE_Logger
    BE_Logger --> BE_DB
```

## Service Responsibilities

- **`apps/web` (React + Vite):** OAuth login, opt-in repository activation (joining `GET /api/github/repos` and `GET /api/repositories` on `github_repo_id`), configuration and template management, and telemetry visualization,
- **`apps/core` (Java 21 + Spring Boot):** GitHub OAuth & RBAC, HMAC SHA-256 webhook verification, short-lived (1h) GitHub App installation token minting at the request of `worker` (see [ADR 004](decisions/004-worker-requests-installation-token.md)), PostgreSQL persistence, Redis job dispatching, and telemetry ingestion,
- **`apps/worker` (Node.js + TypeScript):** Consumes review jobs from Redis, fetches diffs via Octokit, runs local secret sanitization (DLP), executes LLM inference via provider adapters, applies noise/confidence filtering, posts hunk-level inline comments, and reports telemetry back to `core`,

## Opt-In Repository Model

Repositories are **never** stored in PostgreSQL automatically. A database record is created only when a `SUPER_ADMIN`, or a `TEAM_ADMIN` who manages the repository on GitHub, explicitly enables review in the dashboard (see [ADR 008](decisions/008-github-permissions-instead-of-teams.md)). Users only see the intersection of repositories where the GitHub App is installed and that they have permission to access,

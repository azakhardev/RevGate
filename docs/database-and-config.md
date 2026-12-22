# Database & Configuration Hierarchy

RevGate uses **PostgreSQL 16+** with `JSONB` columns for flexible rule inheritance without requiring schema migrations for every new review setting,

## Configuration Inheritance

Settings cascade from platform-wide guardrails down to repository-specific overrides,

```text
Global Config (Platform)  ──▶  Team / Profile (Department)  ──▶  Repository Override
```

1. **`global_config` (single row, `SUPER_ADMIN` only):** Hard organizational guardrails — allowed LLM providers/endpoints, token budgets, data-retention defaults, and baseline model limits,
2. **`teams` / `config_profiles` (`TEAM_ADMIN`):** Shared department rules (e.g., _Backend Java_, _iOS_, _Frontend_) including `id`, `name`, optional `github_team_slug`, and `config` (`JSONB` with guidelines, ignore patterns, strictness, and persona),
3. **`repositories`:** Linked to an optional `team_id` (nullable FK) and an optional `override_config` (`JSONB`) for repository-level exceptions,

## RBAC Roles

- **`SUPER_ADMIN`:** Manages the self-hosted instance, LLM endpoints/keys, token budgets, `global_config`, and creates `teams` / assigns `TEAM_ADMIN` roles. Bootstrapped via `INITIAL_ADMIN_LOGINS`,
- **`TEAM_ADMIN`:** Manages configuration and active repositories **only** for their assigned team; cannot alter other teams' rules or global limits,
- **Developer (Default):** Read-only access to dashboards, repository status, and telemetry for repositories they can access on GitHub.

## Key Runtime Rules

- Never store raw GitHub installation tokens persistently; mint 1-hour JIT tokens on demand in `apps/core`,
- Default local/Docker database name is `rev_gate`.

# Database & Configuration Hierarchy

RevGate uses **PostgreSQL 16+** with `JSONB` columns for flexible rule inheritance without requiring schema migrations for every new review setting.

## Configuration Inheritance

Settings cascade from platform-wide guardrails down to repository-specific overrides:

```text
Global Config (Platform)  ──▶  Team / Profile (Department)  ──▶  Repository Override
```

1. **`global_config` (single row, `SUPER_ADMIN` only):** Hard organizational guardrails — allowed LLM providers/endpoints, token budgets, data-retention defaults, and baseline model limits.
2. **`teams` / `config_profiles` (`TEAM_ADMIN`):** Shared department rules (e.g., _Backend Java_, _iOS_, _Frontend_) including `id`, `name`, optional `github_team_slug`, and `config` (`JSONB` with guidelines, ignore patterns, strictness, and persona).
3. **`repositories`:** Linked to an optional `team_id` (nullable FK) and an optional `override_config` (`JSONB`) for repository-level exceptions.

## Users & RBAC Roles

RevGate persists authenticated GitHub users in PostgreSQL and enforces role-based access control (RBAC) across admin and configuration endpoints.

### `users` Table Fields (Core MVP)

| Column            | Type                 | Notes                                                                                                                             |
| :---------------- | :------------------- | :-------------------------------------------------------------------------------------------------------------------------------- |
| `id`              | `BIGINT` (identity)  | Primary key                                                                                                                       |
| `github_id`       | `BIGINT` (unique)    | Immutable GitHub user ID                                                                                                          |
| `login`           | `VARCHAR`            | GitHub username (updated on login)                                                                                                |
| `avatar_url`      | `VARCHAR`            | GitHub avatar URL (updated on login)                                                                                              |
| `email`           | `VARCHAR` (nullable) | User email if available                                                                                                           |
| `role`            | `VARCHAR`            | `SUPER_ADMIN`, `TEAM_ADMIN`, or `USER` (default: `USER`)                                                                          |
| `state`           | `VARCHAR`            | `ACTIVE` (default) or `DISABLED` (`DISABLED` blocks login and API access with `403 Forbidden`; extensible later, e.g., `PENDING`) |
| `created_at`      | `TIMESTAMPTZ`        | First login                                                                                                                       |
| `last_login_at`   | `TIMESTAMPTZ`        | Updated on every successful OAuth login                                                                                           |
| `session_version` | `INTEGER`            | Increased on logout, which invalidates all earlier session cookies (default: `0`)                                                 |

### `github_tokens` Table Fields

One row per logged-in user, deleted on logout. Token values are encrypted by `core` (see [ADR 007](decisions/007-encrypted-github-user-tokens.md)).

| Column                    | Type                     | Notes                                                           |
| :------------------------ | :----------------------- | :-------------------------------------------------------------- |
| `user_id`                 | `BIGINT`                 | Primary key, references `users`; deleted together with the user |
| `access_token`            | `TEXT`                   | Encrypted GitHub access token                                   |
| `access_token_expires_at` | `TIMESTAMPTZ` (nullable) | `NULL` when the GitHub App issues tokens that do not expire     |
| `refresh_token`           | `TEXT` (nullable)        | Encrypted; replaced on every refresh                            |

### Roles Overview

| Role          | Capabilities                                                                                                                                   |
| :------------ | :--------------------------------------------------------------------------------------------------------------------------------------------- |
| `SUPER_ADMIN` | Full instance access: LLM endpoints/keys, token budgets, `global_config`, teams, user listing, role changes, and changing user account `state` |
| `TEAM_ADMIN`  | Manages configuration and active repositories **only** for their assigned team; cannot alter other teams' rules or global limits               |
| `USER`        | Default role for developers. Read-only access to dashboards, repository status, and telemetry for repositories they can access on GitHub       |

### Bootstrapping Initial `SUPER_ADMIN`

| Env Variable           | Format                                          | Behavior                                                                                 |
| :--------------------- | :---------------------------------------------- | :--------------------------------------------------------------------------------------- |
| `INITIAL_SUPER_ADMINS` | Comma-separated GitHub usernames or numeric IDs | Automatically assigns `SUPER_ADMIN` on the user's first login; all others receive `USER` |

- **Prefer IDs:** a GitHub login can be renamed and then taken by someone else; the numeric ID never changes. Find it at `https://api.github.com/users/<login>`. A digits-only entry is always treated as an ID.
- **First login only:** changing the variable later does not affect existing users.
- **Safety rule:** An admin cannot demote or set their own `state` to `DISABLED` if it would leave the instance without any `ACTIVE` `SUPER_ADMIN`.

## Key Runtime Rules

- Flyway owns the schema (`apps/core/src/main/resources/db/migration`) and applies new migrations when `core` starts. Never edit a merged migration; add a new version instead.
- Store GitHub user tokens only encrypted, through `GitHubTokenService`.
- Never store raw GitHub installation tokens persistently; mint 1-hour JIT tokens on demand in `apps/core`.
- Default local/Docker database name is `rev_gate`.

# Database & Configuration Hierarchy

RevGate uses **PostgreSQL 16+** with `JSONB` columns, so new review settings do not require schema migrations.

## ER Diagram

The target schema for all Must and Should features in [`ROADMAP.md`](../ROADMAP.md). Each story adds only the tables and columns it uses (see [Schema Rollout](#schema-rollout)).

```mermaid
erDiagram
    users ||--o| github_tokens : "has"
    users |o--o{ config_templates : "created"
    repositories ||--o{ pull_requests : "has"
    pull_requests ||--o{ review_runs : "is reviewed in"
    review_runs ||--o{ review_comments : "produces"

    global_config {
        smallint id PK "always 1"
        jsonb strict_rules "cannot be overridden, may be empty"
        jsonb defaults "can be overridden, may be empty"
    }
    users {
        bigint id PK
        bigint github_id UK
        varchar login
        varchar avatar_url "nullable"
        varchar email "nullable"
        varchar role "SUPER_ADMIN, TEAM_ADMIN, USER"
        varchar state "ACTIVE, DISABLED"
        int session_version
        timestamptz created_at
        timestamptz last_login_at "nullable"
    }
    github_tokens {
        bigint user_id PK, FK
        text access_token "encrypted"
        timestamptz access_token_expires_at "nullable"
        text refresh_token "encrypted, nullable"
    }
    config_templates {
        bigint id PK
        bigint created_by FK "nullable"
        varchar name UK
        varchar description "nullable"
        jsonb config
        timestamptz created_at
    }
    repositories {
        bigint id PK
        bigint github_repo_id UK
        bigint installation_id
        varchar owner
        varchar name
        boolean enabled
        jsonb config "nullable"
        timestamptz created_at
    }
    pull_requests {
        bigint id PK
        bigint repository_id FK "unique with number"
        int number "unique with repository_id"
        varchar last_reviewed_commit_sha "nullable"
        bigint summary_comment_id "nullable"
        timestamptz muted_until "nullable"
        timestamptz context_reset_at "nullable"
        timestamptz opened_at "nullable"
        timestamptz merged_at "nullable"
        timestamptz closed_at "nullable"
    }
    review_runs {
        bigint id PK
        bigint pull_request_id FK
        varchar trigger "PULL_REQUEST, COMMENT, MANUAL"
        varchar triggered_by "GitHub login, nullable"
        varchar status "QUEUED, RUNNING, COMPLETED, FAILED"
        varchar head_sha "nullable"
        jsonb config_snapshot
        bigint check_run_id "nullable"
        int input_tokens "nullable"
        int output_tokens "nullable"
        text error "nullable"
        timestamptz created_at
        timestamptz started_at "nullable"
        timestamptz finished_at "nullable"
    }
    review_comments {
        bigint id PK
        bigint review_run_id FK
        bigint github_comment_id UK "NULL when filtered out"
        varchar file_path
        int line
        varchar category
        numeric confidence
        text body
        text justification
        boolean has_suggestion
        varchar filter_reason "NULL when published"
        boolean excluded_from_context
        timestamptz resolved_at "nullable"
    }
```

### Table Purpose

| Table              | Purpose                                                                                                                        |
| :----------------- | :----------------------------------------------------------------------------------------------------------------------------- |
| `global_config`    | Single row; one instance serves one organization (see [ADR 005](decisions/005-github-app-per-instance.md))                     |
| `users`            | Everyone who has logged in, with their role and state                                                                          |
| `github_tokens`    | Lets `core` ask GitHub what a user can access after login                                                                      |
| `config_templates` | Saved configurations that prefill the repository form                                                                           |
| `repositories`     | Repositories where review was activated at least once; disabling keeps the row and its configuration                           |
| `pull_requests`    | What must be remembered between reviews of one PR: last reviewed commit, mute, summary comment                                 |
| `review_runs`      | One row per review: status, tokens, errors and the configuration used. Waiting jobs are in Redis, not here                     |
| `review_comments`  | Findings reported by `worker`, including filtered-out ones. `worker` posts to GitHub directly; this is a record for telemetry |

### Schema Rollout

| Table or columns                                                                                    | Added in                 |
| :-------------------------------------------------------------------------------------------------- | :----------------------- |
| `users`, `github_tokens`                                                                            | E1 (done)                |
| `repositories` without `config`                                                                     | E2-2                     |
| `global_config`, `config_templates`, `repositories.config`                                          | E2-3                     |
| `pull_requests` (`id`, `repository_id`, `number`), `review_runs` without tokens and `check_run_id`  | E2-6                     |
| `review_comments`, token columns, remaining `pull_requests` columns, `check_run_id`                 | With the feature (E3–E8) |

### Schema Rules

- **`triggered_by` is text:** someone can request a review in a PR comment without ever logging in to RevGate.
- **`config_snapshot`** stores the effective configuration, so results can be traced to the settings that produced them.
- **No link to templates:** `repositories` does not reference `config_templates`, because template values are copied.
- **Repository selector:** the list of available repositories comes live from GitHub and is not stored.

## Configuration Inheritance

```text
Built-in defaults  ──▶  Global defaults  ──▶  Repository configuration  ──▶  Strict global rules applied last
```

| Level                        | Stored in                    | Edited by                                             | Purpose                              |
| :--------------------------- | :--------------------------- | :---------------------------------------------------- | :----------------------------------- |
| **Built-in defaults**        | `core` code                  | Nobody                                                | Values used when nothing else is set |
| **Global defaults**          | `global_config.defaults`     | `SUPER_ADMIN`                                         | Optional defaults of the organization |
| **Repository configuration** | `repositories.config`        | A `TEAM_ADMIN` managing the repository, `SUPER_ADMIN` | Settings of one repository           |
| **Strict global rules**      | `global_config.strict_rules` | `SUPER_ADMIN`                                         | Optional limits no repository can bypass |

- **Everything global is optional:** a new instance starts with empty global defaults and strict rules, so admins configure their repositories freely. A `SUPER_ADMIN` can fill in only some fields.
- A missing field is inherited from the previous level.
- `model` has no built-in default. Until it is set globally or in the repository, reviews cannot run.
- API keys are never part of the configuration; they stay in environment variables.

### Templates

A template is a saved configuration that prefills the repository form (see [ADR 009](decisions/009-templates-prefill-configuration.md)). It is not an inheritance level.

- Selecting a template copies its values into the form, where they can be edited before saving.
- Nothing links the repository to the template afterwards; changing or deleting a template does not affect any repository.
- Everyone who can configure a repository can use every template. Only its creator or a `SUPER_ADMIN` can edit or delete it.

### Configuration Fields

| Field                 | Values                                                                                                  | Built-in default | Merge                                  |
| :-------------------- | :------------------------------------------------------------------------------------------------------ | :------------- | :------------------------------------- |
| `model`               | `{ provider, name }`                                                                                    | None           | Repository value wins                  |
| `triggerMode`         | `AUTO`, `ON_DEMAND`                                                                                     | `AUTO`         | Repository value wins                  |
| `reviewDrafts`        | Boolean                                                                                                 | `false`        | Repository value wins                  |
| `focusAreas`          | `SECURITY`, `FUNCTIONAL_BUGS`, `MAINTAINABILITY`, `READABILITY`, `ARCHITECTURE`, `PERFORMANCE`          | All            | Repository list replaces the default   |
| `confidenceThreshold` | `0`–`1`                                                                                                 | `0.8`          | Repository value wins                  |
| `maxComments`         | Positive integer                                                                                        | `10`           | Repository value wins                  |
| `tone`                | `CONCISE`, `BALANCED`, `DETAILED`                                                                       | `CONCISE`      | Repository value wins                  |
| `persona`             | `NEUTRAL`, `EDUCATIONAL`, `STRICT`, `MENTOR`                                                            | `NEUTRAL`      | Repository value wins                  |
| `prSummary`           | Boolean                                                                                                 | `true`         | Repository value wins                  |
| `statusCheck`         | Boolean                                                                                                 | `false`        | Repository value wins                  |
| `ignore`              | Lists: `branches`, `authors`, `labels`, `paths`, `keywords`, `packages`                                 | Empty          | Global and repository lists combined   |
| `guidelines`          | Text (knowledge base)                                                                                   | Empty          | Joined: global, then repository        |
| `guidelineFiles`      | Paths to Markdown files in the repository                                                               | Empty          | Global and repository lists combined   |
| `rules`               | List of `{ id, text, enabled }`                                                                         | Empty          | Merged by `id`; a repository can disable a global rule |

### Strict Global Rules

An empty field means no restriction.

| Field                 | Effect                                                                                   |
| :-------------------- | :--------------------------------------------------------------------------------------- |
| `allowedModels`       | Other models are rejected; a saved model that is no longer allowed is replaced by the global default, if there is one |
| `mandatoryFocusAreas` | Always added to `focusAreas`                                                             |
| `mandatoryGuidelines` | Always placed before all other guidelines                                                |
| `maxCommentsLimit`    | Upper limit for `maxComments`                                                            |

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
| `session_version` | `INTEGER`            | Increased on logout and when the user is disabled, which invalidates all earlier session cookies (default: `0`)                   |

### `github_tokens` Table Fields

One row per logged-in user, deleted on logout and when the user is disabled. Token values are encrypted by `core` (see [ADR 007](decisions/007-encrypted-github-user-tokens.md)).

| Column                    | Type                     | Notes                                                           |
| :------------------------ | :----------------------- | :-------------------------------------------------------------- |
| `user_id`                 | `BIGINT`                 | Primary key, references `users`; deleted together with the user |
| `access_token`            | `TEXT`                   | Encrypted GitHub access token                                   |
| `access_token_expires_at` | `TIMESTAMPTZ` (nullable) | `NULL` when the GitHub App issues tokens that do not expire     |
| `refresh_token`           | `TEXT` (nullable)        | Encrypted; replaced on every refresh                            |

### Roles Overview

The role says **what** a user may do; GitHub says **in which repositories** (see [ADR 008](decisions/008-github-permissions-instead-of-teams.md)).

| Role          | Capabilities                                                                                                                                                   |
| :------------ | :------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `SUPER_ADMIN` | Global configuration, all templates, user administration; activates and configures every repository they can access on GitHub                                  |
| `TEAM_ADMIN`  | Creates templates and edits their own; activates and configures repositories where GitHub gives them `admin` or `maintain`                                     |
| `USER`        | Default role for developers. Read-only access to configuration, repository status, and telemetry for repositories they can access on GitHub                   |

### Bootstrapping Initial `SUPER_ADMIN`

| Env Variable           | Format                                          | Behavior                                                                                 |
| :--------------------- | :---------------------------------------------- | :--------------------------------------------------------------------------------------- |
| `INITIAL_SUPER_ADMINS` | Comma-separated GitHub usernames or numeric IDs | Automatically assigns `SUPER_ADMIN` on the user's first login; all others receive `USER` |

- **Prefer IDs:** a GitHub login can be renamed and then taken by someone else; the numeric ID never changes. Find it at `https://api.github.com/users/<login>`. A digits-only entry is always treated as an ID.
- **First login only:** changing the variable later does not affect existing users.
- **Safety rule:** The last `ACTIVE` `SUPER_ADMIN` cannot be demoted or disabled, by themselves or by anyone else.

## Key Runtime Rules

- Flyway owns the schema (`apps/core/src/main/resources/db/migration`) and applies new migrations when `core` starts. Never edit a merged migration; add a new version instead.
- Store GitHub user tokens only encrypted, through `GitHubTokenService`.
- Never store raw GitHub installation tokens persistently; mint 1-hour JIT tokens on demand in `apps/core`.
- Default local/Docker database name is `rev_gate`.

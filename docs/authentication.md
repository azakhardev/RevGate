# Authentication & GitHub Access

How a user logs in, how `core` recognizes them afterwards, and how it calls GitHub on their behalf. All classes are in `apps/core`.

## Two GitHub Identities

| Identity | Proof                                                      | Answers                                       | Classes                                                                            |
| :------- | :--------------------------------------------------------- | :-------------------------------------------- | :--------------------------------------------------------------------------------- |
| The app  | JWT signed with the app's private key, valid for 5 minutes | Is the app configured? Where is it installed? | `GitHubAppJwtProvider`, `GitHubAppClient`, `GitHubAppService`                      |
| The user | OAuth access token from login, normally valid for 8 hours  | What can this person access?                  | `OAuthClientConfig`, `OAuthLoginHandler`, `GitHubTokenService`, `GitHubUserClient` |

The app identity alone would show every user all repositories. The user identity limits the list to what that person can access on GitHub.

## Credentials

| Credential                  | Stored in                                  | Lifetime                                                           | Purpose                                 |
| :-------------------------- | :----------------------------------------- | :----------------------------------------------------------------- | :-------------------------------------- |
| `REVGATE_SESSION`           | Browser, `HttpOnly` cookie                 | 8 hours, renewed while active                                      | Identifies the user to `core`           |
| `XSRF-TOKEN`                | Browser, cookie readable by the web app    | Browser session                                                    | Protects requests that change data      |
| `JSESSIONID`                | Browser cookie; its data is in core memory | Only during login                                                  | Holds the OAuth `state`, then the token |
| GitHub access/refresh token | `github_tokens` table, AES-256-GCM         | 8 hours / 6 months, deleted on logout or when the user is disabled | Calls GitHub as the user                |
| App JWT                     | Not stored                                 | 5 minutes                                                          | Calls GitHub as the app                 |

GitHub tokens are never sent to the browser. Their encryption key is derived from `JWT_SECRET`; if it changes, all users have to log in again.

## Login

Spring Security handles everything up to loading the profile. RevGate code starts at `OAuthLoginHandler`.

```mermaid
sequenceDiagram
    autonumber
    actor B as Browser
    box apps/core
        participant S as Spring Security
        participant H as OAuthLoginHandler
        participant DB as PostgreSQL
    end
    participant GH as GitHub

    B->>S: GET /oauth2/authorization/github
    S-->>B: Redirect to GitHub with a random state (JSESSIONID)
    B->>GH: User approves the login
    GH-->>B: Redirect to core with code and state
    B->>S: GET /login/oauth2/code/github
    S->>S: Compare state with JSESSIONID session
    S->>GH: Exchange code and client secret
    GH-->>S: Access token, refresh token
    S->>GH: GET /user
    GH-->>S: ID, login, avatar, email
    S->>S: Keep tokens in JSESSIONID session
    S->>H: onAuthenticationSuccess
    H->>H: Read tokens, end JSESSIONID session
    H->>DB: Create or update user (UserService)
    alt Account is active
        H->>DB: Save encrypted tokens (GitHubTokenService)
        H-->>B: Set REVGATE_SESSION, redirect to /dashboard
    else Account is disabled
        H-->>B: Redirect to /login?error=ACCOUNT_DISABLED
    end
```

If the user cancels, the `state` does not match, or GitHub rejects the code, Spring calls `onAuthenticationFailure` instead, which redirects to `/login?error=LOGIN_FAILED`.

## Listing Repositories

```mermaid
sequenceDiagram
    autonumber
    actor B as Browser
    box apps/core
        participant F as SessionAuthenticationFilter
        participant R as GitHubRepositoryService
        participant T as GitHubTokenService
        participant DB as PostgreSQL
    end
    participant GH as GitHub

    B->>F: GET /api/github/repos with REVGATE_SESSION
    F->>DB: Load user, compare session version and state
    F->>R: getRepositories (through the controller)
    R->>T: getAccessToken
    T->>DB: SELECT ... FOR UPDATE (locks the user's token)
    opt Access token expires within 5 minutes
        T->>GH: Exchange refresh token
        GH-->>T: New access and refresh token
        T->>DB: Save encrypted tokens
    end
    T-->>R: Access token (lock released)
    R->>GH: GET /user/installations
    loop Each installation that is not suspended, each page
        R->>GH: GET /user/installations/{id}/repositories
    end
    opt List is empty
        R->>GH: Is the app installed anywhere? (as the app, cached for 1 minute)
    end
    R-->>B: Installation status and repositories
```

- **Lock:** GitHub accepts each refresh token only once. Without the lock, two parallel requests would send the same one and the second would fail.
- **Empty list:** GitHub returns the same empty list when the app is not installed and when the user has no access, so the app identity is used to tell them apart.

| Situation                                                  | Response                                              |
| :--------------------------------------------------------- | :---------------------------------------------------- |
| No valid session                                           | `401 UNAUTHENTICATED`                                 |
| Account disabled                                           | `403 ACCOUNT_DISABLED`                                |
| GitHub token missing, unreadable, revoked or not renewable | `403 GITHUB_AUTHORIZATION_REQUIRED`                   |
| GitHub unreachable or failing                              | `502 GITHUB_UNAVAILABLE`                              |
| App not installed anywhere                                 | `200`, `installationStatus: GITHUB_APP_NOT_INSTALLED` |
| App installed, user has no access                          | `200`, `installationStatus: INSTALLED`, empty list    |

## Logout

```mermaid
sequenceDiagram
    autonumber
    actor B as Browser
    box apps/core
        participant A as AuthController
        participant U as UserService
        participant DB as PostgreSQL
    end

    B->>A: POST /api/auth/logout with X-XSRF-TOKEN
    A->>U: endSessions
    U->>DB: Increase session_version if the cookie is current
    U->>DB: Delete GitHub tokens
    A-->>B: Clear REVGATE_SESSION
```

Increasing `session_version` invalidates every earlier cookie, so logout applies to all devices. An outdated cookie changes nothing in the database.

## User Administration

Only a `SUPER_ADMIN` can use these endpoints (`UserController`); everyone else gets `403 ACCESS_DENIED`.

| Endpoint                       | Body                      | Effect                                                                   |
| :----------------------------- | :------------------------ | :----------------------------------------------------------------------- |
| `GET /api/users`               | –                         | Searches, filters, sorts and pages everyone who has logged in            |
| `PATCH /api/users/{id}/role`   | `{ "role": "USER" }`      | Changes the role; it applies to the user's next request                  |
| `PATCH /api/users/{id}/status` | `{ "state": "DISABLED" }` | Blocks login and API access, ends all sessions, deletes the GitHub token |

`GET /api/users` query parameters, all optional:

| Parameter   | Values                                        | Default |
| :---------- | :-------------------------------------------- | :------ |
| `search`    | Part of the GitHub login, case-insensitive    | –       |
| `state`     | `ACTIVE`, `DISABLED`                          | Both    |
| `sort`      | `LOGIN`, `ROLE` (highest first), `LAST_LOGIN` | `LOGIN` |
| `direction` | `ASC`, `DESC`                                 | `ASC`   |
| `page`      | Starts at 0                                   | `0`     |
| `size`      | 1–100                                         | `20`    |

Paged endpoints share one format, `PageResponse`: `items`, `page`, `totalPages`, `totalEntries`.

- **Role is not in the cookie:** `SessionAuthenticationFilter` loads the user on every request anyway to check `state` and `session_version`, so the role is always current at no extra cost.
- **Web app:** `/admin/users` is shown only to a `SUPER_ADMIN`; `RequireSuperAdmin` redirects everyone else to `/dashboard`. This is only for convenience, the protection is in `core`.
- **Reactivated users** have to log in again.
- **Last super admin:** demoting or disabling the only active `SUPER_ADMIN` returns `409 LAST_SUPER_ADMIN`. The active super admins are locked during the check, so two admins cannot demote each other at the same time.
- **Other errors:** `400 INVALID_REQUEST` (invalid body or parameter), `404 USER_NOT_FOUND`.

## Where to Look in the Code

| Class                                  | Responsibility                                                              |
| :------------------------------------- | :-------------------------------------------------------------------------- |
| `configuration/SecurityConfig`         | Public endpoints, CSRF, CORS; connects the login handler and session filter |
| `configuration/OAuthClientConfig`      | GitHub login addresses and credentials for Spring Security                  |
| `configuration/GitHubClientConfig`     | Shared HTTP client: base URL, timeouts, headers                             |
| `security/OAuthLoginHandler`           | Turns a finished GitHub login into a RevGate session                        |
| `security/SessionCookieService`        | Signs, reads and clears the session cookie                                  |
| `security/SessionAuthenticationFilter` | Loads the user for each protected request                                   |
| `security/GitHubAppJwtProvider`        | Signs the app JWT with the private key                                      |
| `controllers/UserController`           | User administration endpoints, `SUPER_ADMIN` only                           |
| `services/UserService`                 | Records logins, ends sessions, changes roles and states                     |
| `services/GitHubTokenService`          | Encrypts, stores and refreshes GitHub tokens                                |
| `services/GitHubAppClient`             | GitHub API calls as the app                                                 |
| `services/GitHubUserClient`            | GitHub API calls as the user                                                |
| `services/GitHubAppService`            | Checks the app configuration and installation                               |
| `services/GitHubRepositoryService`     | Combines the above into the repository list                                 |
| `repositories/GitHubTokenRepository`   | Database access to `github_tokens`, including the lock                      |

To follow the flow live, set breakpoints in `OAuthLoginHandler.onAuthenticationSuccess` and `GitHubTokenService.getAccessToken`.

Related decisions: [ADR 006](decisions/006-cookie-session-authentication.md) (sessions), [ADR 007](decisions/007-encrypted-github-user-tokens.md) (GitHub tokens).

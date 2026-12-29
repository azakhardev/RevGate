# 006: Cookie-Based Session Authentication

- **Status:** Accepted
- **Date:** 2026-12-28

**Context:** After GitHub OAuth, the browser needs a RevGate session. A token in `localStorage` can be read by any script on the page. Disabled users and role changes must take effect immediately, and `core` should not need shared session storage.

**Decision:** `core` issues its own signed JWT in an `HttpOnly`, `SameSite=Lax` cookie that is `Secure` when `WEB_URL` uses https. The token contains only the user ID and a session version; the user and role are loaded from PostgreSQL on every protected request, and the token is rejected unless its version matches `users.session_version`. Logout increases that version, which invalidates every earlier token. A session lasts 8 hours and is renewed while the user is active. There is no separate refresh token. Requests that change data also require a CSRF token. The user's GitHub token is stored separately and never sent to the browser (see [ADR 007](007-encrypted-github-user-tokens.md)).

**Consequences:**

- **Pros:**
  - Scripts cannot read the session token.
  - Logging out, disabling a user or changing a role applies to the next request, also for copied tokens.
  - No refresh endpoint, token storage, or token handling in the web app.
- **Cons:**
  - Each protected request costs one database lookup by primary key.
  - Logout applies to all devices; logging out a single device would need a `sessions` table.
  - A stolen token can be renewed until the user logs out, is disabled, or `JWT_SECRET` is changed.
  - `web` and `core` must share a host name, because the web app reads the CSRF cookie. Deployments on separate domains need a reverse proxy.
  - The OAuth handshake uses a short-lived in-memory servlet session, so multiple `core` instances need sticky sessions during login.

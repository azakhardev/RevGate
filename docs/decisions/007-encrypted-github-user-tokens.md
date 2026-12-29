# 007: Encrypted Storage of GitHub User Tokens

- **Status:** Accepted
- **Date:** 2026-12-29

**Context:** Listing repositories a user can access requires calling GitHub with that user's token, long after login. The app's own identity would return every repository of the installation, regardless of who asks. ADR 006 discarded the token after login and left its storage open.

**Decision:** `core` stores each user's GitHub access and refresh token in the `github_tokens` table, encrypted with AES-256-GCM. The key is derived from `JWT_SECRET`. Expired access tokens are refreshed on demand while the row is locked, because GitHub accepts each refresh token only once. Logout deletes the row. When a token is missing, unreadable, revoked or cannot be refreshed, `core` returns `GITHUB_AUTHORIZATION_REQUIRED` and the user logs in with GitHub again. Tokens are never sent to the browser. `GET /api/github/repos` uses only the user token, because GitHub already limits the result to repositories that both the app and the user can access.

**Consequences:**

- **Pros:**
  - Users see only repositories they can access on GitHub, without copying GitHub permissions into RevGate.
  - Tokens survive restarts and work with multiple `core` instances.
  - A leaked database backup does not expose usable tokens.
  - No additional secret to configure.
- **Cons:**
  - Anyone with both the database and `JWT_SECRET` can decrypt the tokens.
  - Changing `JWT_SECRET` makes stored tokens unreadable; it also ends all sessions, so users log in again anyway.
  - A refresh holds a database connection and row lock while waiting for GitHub (5-second timeouts).
  - Logout deletes the tokens but does not revoke them on GitHub.
  - One token is stored per user, so the latest login replaces the previous one.

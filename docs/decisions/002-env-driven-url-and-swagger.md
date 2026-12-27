# 002: Environment-Driven URLs and Swagger Configuration

- **Status:** Accepted
- **Date:** 2026-12-24

**Context:** RevGate is an open-source, self-hosted platform intended to run across different teams and environments. Hardcoding deployment URLs in source code or bundling production hosts into the static GitHub Pages documentation breaks portability.

**Decision:** All runtime URLs and CORS settings are configured exclusively via environment variables (`.env`), keeping `http://localhost:8080` as the default fallback in `docs/openapi.json` for GitHub Pages.

| Variable               | Purpose                                                     |
| :--------------------- | :---------------------------------------------------------- |
| `CORS_ALLOWED_ORIGINS` | Permitted frontend origins for cross-origin API requests    |
| `VITE_API_URL`         | Target Core API URL for frontend builds                     |
| `APP_API_URL`          | Explicit server URL for live Swagger behind a reverse proxy |
| `GITHUB_APP_SLUG`      | Constructs the GitHub App installation URL dynamically      |

**Consequences:**

- **Pros:**
  - Same GHCR images run in any environment without code changes.
  - Live Swagger (`/swagger-ui.html`) automatically reflects the host environment.
- **Cons:**
  - `VITE_API_URL` is baked at build time unless Nginx proxies `/api/*` on the same origin.
  - Static GitHub Pages Swagger requires manual updates to `docs/openapi.json` if a public demo server is added later.

# 003: Vertical-Slice Walking Skeleton and RBAC Bootstrapping

- **Status:** Accepted
- **Date:** 2026-12-24

**Context:** Splitting Epic 1 into backend-only and frontend-only tasks delays end-to-end verification and introduces premature features (such as repository ON/OFF toggles before webhooks exist). The system also needs a clean way to bootstrap the first administrator in self-hosted deployments.

**Decision:** Restructure Epic 1 (`E1-1` to `E1-4`) as vertical-slice stories combining FE, BE, PostgreSQL, and real GitHub API integration without mocks. Bootstrap initial `SUPER_ADMIN` accounts via `INITIAL_SUPER_ADMINS` in `.env`, expose explicit GitHub App health states, and defer repository ON/OFF toggles and _request access_ workflows.

**Consequences:**

- **Pros:**
  - Real end-to-end communication (React ↔ Spring Boot ↔ PostgreSQL ↔ GitHub) is verified early.
  - Clear UX diagnostics for missing credentials (`GITHUB_APP_NOT_CONFIGURED`) and missing installations (`GITHUB_APP_NOT_INSTALLED`).
  - Zero-touch `SUPER_ADMIN` provisioning on first login.
- **Cons:**
  - Repository listing is read-only until webhook handling and DB configuration land in `E2`/`E3`.

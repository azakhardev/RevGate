# 008: GitHub Repository Permissions Instead of Teams

- **Status:** Accepted
- **Date:** 2026-12-31

**Context:** A `TEAM_ADMIN` configures only the repositories of their own team, but the role alone does not say which ones. Storing teams in RevGate would duplicate GitHub and need manual upkeep. Reading GitHub teams needs extra requests per team, and personal accounts have no teams.

**Decision:** RevGate stores no teams. A `TEAM_ADMIN` manages a repository when GitHub reports `admin` or `maintain` for them in the `permissions` of `GET /user/installations/{id}/repositories`, which `core` already calls. The role in `users` says what a user may do, GitHub says where. A `SUPER_ADMIN` manages every repository they can access.

**Consequences:**

- **Pros:**
  - No team tables, synchronization or additional request.
  - Permission changes on GitHub apply in RevGate without further setup.
  - Works for organizations and personal accounts.
- **Cons:**
  - A GitHub team with only `write` access does not count, even for its maintainer.
  - Checking a permission requires GitHub to be reachable.
  - Results cannot be grouped by team in the dashboard.

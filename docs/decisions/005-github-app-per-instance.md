# 005: One Private GitHub App per Instance

- **Status:** Accepted
- **Date:** 2026-12-27

**Context:** RevGate is self-hosted by independent organizations. A GitHub App shared by all instances would require distributing its private key, and anyone holding that key could act as the app on every installation. Setup mistakes are also hard to spot, because GitHub returns empty lists rather than errors when an app is not installed.

**Decision:** Each instance registers its own private GitHub App and provides the credentials through environment variables. RevGate ships no default app. `core` starts without credentials and exposes `GET /api/github-app/status`, which verifies the app and its installations with GitHub. The dashboard blocks its content until the app is ready.

**Consequences:**

- **Pros:**
  - Instances are isolated; a leaked key affects only one organization.
  - A private app can only be installed by its owner, so no repository allowlist is needed.
  - Missing, rejected and uninstalled apps are reported separately.
- **Cons:**
  - Every instance requires manual app registration before first use.
  - A private app covers a single account or organization.
  - The status is cached for 1 minute, so changes on GitHub appear with a delay.

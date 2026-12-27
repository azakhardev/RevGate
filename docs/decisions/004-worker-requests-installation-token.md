# 004: Worker Requests GitHub Installation Tokens at Job Start

- **Status:** Proposed
- **Date:** 2026-12-27

**Context:** The planned flow mints a 1-hour GitHub App installation token in `core` before the review job is enqueued. If the token travels in the job payload, it is written to Redis, which uses a persistent volume, although installation tokens must never be stored persistently. A token minted before queueing can also expire while the job waits or is retried.

**Decision:** Job payloads carry only identifiers (e.g., installation ID, repository ID, PR number), never tokens. When `worker` starts a job, it requests a token scoped to that repository from an internal, authenticated `core` endpoint and keeps it only in memory. The GitHub App private key stays in `core`.

**Consequences:**

- **Pros:**
  - No GitHub credentials are stored in Redis or its volume.
  - Every job, including a retry, starts with a fresh token.
  - `core` can re-check that the repository is still active before issuing a token.
- **Cons:**
  - `worker` depends on `core` being reachable when a job starts.
  - The internal endpoint needs its own service-to-service authentication and must not be publicly exposed.
  - Jobs running longer than one hour must request a new token.

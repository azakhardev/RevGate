# 001: Platform Releases and Independent Service Versioning

- **Status:** Accepted
- **Date:** 2026-12-23

**Context:** RevGate is a monorepo containing three independently built services (`web`, `core`, `worker`). Using a single version number across all services creates unnecessary version bumps, while relying on `:latest` tags makes rollbacks and release auditing unreliable.

**Decision:** Each service maintains its own SemVer version in its manifest (`package.json` / `pom.xml`), while GitHub Releases act as platform-level snapshots linked to immutable `:sha-<commit>` GHCR image tags. A Fine-grained PAT (`RELEASE_TOKEN`) is used in `release.yml` so creating a release automatically triggers `docker-publish.yml`.

**Consequences:**

- **Pros:**
  - Services evolve independently without coupling version numbers.
  - Every platform release maps to exact, immutable container builds.
  - Single-click release automation via `RELEASE_TOKEN`.
- **Cons:**
  - Release notes require a mapping table between platform tag, app versions, and `:sha-<commit>` tags.
  - `RELEASE_TOKEN` must be rotated periodically.

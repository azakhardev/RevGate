# 009: Configuration Templates Only Prefill Values

- **Status:** Accepted
- **Date:** 2026-12-31

**Context:** Repositories often start from the same review configuration, and an organization needs rules nobody can bypass. Linking repositories to a shared template would add an inheritance level and let one edit change other people's repositories.

**Decision:** A template is a saved configuration. Selecting it copies its values into the repository form, where they can be edited before saving; no link is stored. The effective configuration is `Built-in defaults -> Global defaults -> Repository configuration`, with strict global rules applied last. Global defaults and strict rules are optional and start empty. Every template is available to the whole organization; only its creator or a `SUPER_ADMIN` can edit or delete it.

**Consequences:**

- **Pros:**
  - Only two levels to configure, and the global one can stay empty.
  - Editing or deleting a template never affects existing repositories.
  - Applying a template needs no special endpoint; the web app reads it and saves the repository configuration as usual.
- **Cons:**
  - Improvements to a template do not reach repositories that already used it. Rules that must apply everywhere belong in the global configuration.
  - RevGate does not record which template a repository started from.

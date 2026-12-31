# RevGate — Feature Roadmap (MoSCoW)

A living checklist of planned features and settings for **RevGate**, inspired by modern AI code review platforms (such as Greptile) and backed by empirical software engineering research.

> **Legend:** 🔴 Must Have · 🟡 Should Have · 🔵 Could Have · ⚪ Won't Have (Post-Thesis / Backlog)

---

## 🔴 Must Have (MVP Core)

### 1. Repository Management & Triggering

- [x] **Repository selector** — Browse repositories authorized via the GitHub App.
- [ ] **Enable/Disable toggle** — Per-repository checkbox to turn automated code review ON or OFF without modifying target repositories.
- [ ] **On-demand code review** — Trigger a review manually (e.g., via a PR comment command like `/cr-pls`).

### 2. Model Configuration & Security

- [ ] **LLM provider & model selection** — Choose supported AI providers and models per repository.
- [ ] **Review focus areas** — Configurable checkboxes to focus the review on:
  - Security (vulnerabilities & data leaks)
  - Functional bugs (_Code Bugs_)
  - Maintainability & tests (_Maintainability_)
  - Readability & formatting (_Readability_)
  - Architecture & design patterns (_Code Design_)
  - Performance optimization (_Performance_)
- [ ] **Confidence threshold slider** — Configure a minimum confidence score (e.g., `80%`) in the dashboard; the worker silently discards any AI finding below the threshold.
- [ ] **Sensitive data sanitization (Local DLP filter)** — Before sending any diff to an external LLM API, the Node.js worker runs a local regex/secret-detection scan (e.g., AWS keys, JWTs, DB passwords, internal IPs) and replaces matches with placeholders like `[REDACTED_API_KEY]`.

### 3. Review Output & Telemetry

- [ ] **Hunk-level inline comments** — Post targeted review feedback directly on relevant diff lines.
- [ ] **Copy-paste code suggestions** — Provide actionable, one-click committable code fixes (GitHub suggestion blocks).
- [ ] **Structured validation summary (Confidence score)** — Force structured JSON output containing `justification`, `category`, and `confidence` (e.g., `0.85`).
- [ ] **Resolution rate tracking** — Measure how many AI-generated comments lead to actual code changes.

---

## 🟡 Should Have

### 1. Repository Management & Triggering

- [ ] **Ignore filters** — Exclude reviews or specific paths based on:
  - Branches
  - Authors
  - Labels / tags
  - File paths / globs
  - Keywords
  - Package/library allowlist & denylist
- [ ] **GitHub Status Checks** — Report check status (_Success_ vs. _Changes Requested_) based on the configured confidence threshold.
- [ ] **Rate limiting & Mute toggle** — Cap comments per minute / per PR and allow temporarily muting the bot so it doesn't interrupt human discussions.
- [ ] **Draft PR pre-review mode** — Option to run lightweight pre-reviews on draft pull requests before marking them ready for human reviewers.
- [ ] **Superadmin role** — Global role for managing user permissions and organization-wide defaults. Roles are stored in PostgreSQL.
- [ ] **Team admin role** — Configures review rules for repositories where GitHub gives them `admin` or `maintain`; other users can only view them.

### 2. Context & Rules

- [ ] **Configuration inheritance** — Optional global defaults with per-repository overrides, and optional strict global rules nobody can bypass.
- [ ] **Configuration templates** — Saved configurations that prefill the repository form and can be edited before saving; available to the whole organization.
- [ ] **Knowledge base** — Custom cross-repo instructions, standalone rule lists, and routing to repository markdown files (plus future auto-documentation from rules).
- [ ] **Context & memory management** — Ability to clear chat/review history or discard previous misleading threads so earlier errors don't bias future reviews.
- [ ] **Dynamic custom rules** — UI list allowing teams to add, edit, and toggle individual review rules ON/OFF.
- [ ] **Maximum comment limit** — Rank generated comments and post only the highest-value findings that fit within the configured cap.

### 3. Model Configuration & Filtering

- [ ] **Comment verbosity & tone** — Control comment length and communication style.
- [ ] **Assistant persona** — Selectable reviewer style (e.g., _Educational_, _Strict Reviewer_, _Mentor_).

### 4. Output & Telemetry

- [ ] **PR Summary** — High-level automated summary of pull request changes.
- [ ] **Token usage telemetry** — Track input/output token consumption per review and per repository.

---

## 🔵 Could Have

### 1. Triggering & Noise Reduction

- [ ] **Max PR size limit** — Skip or summarize pull requests exceeding a configurable line/file count.
- [ ] **Include/exclude test files** — Toggle whether test suites are analyzed during review.
- [ ] **Suppress redundant reviews (Incremental diffs)** — Track previously reviewed commit SHAs so small follow-up pushes only review new changes rather than repeating old feedback.

### 2. Model & Privacy Settings

- [ ] **Output language selection** — Switch review comment language (e.g., `EN`, `CZ`).
- [ ] **Privacy & data retention opt-out** — Explicit setting to disable prompt logging and prevent corporate data from being used for LLM training.
- [ ] **Adaptive review depth** — Dynamically adjust detail and strictness based on the PR author's familiarity/commit history in the repository.

### 3. Output & Analytics

- [ ] **Comment customization** — Configurable prefix prepended to bot comments.
- [ ] **Cost & CO₂ estimation** — Calculate and display estimated LLM API cost and carbon footprint per prompt or per repository.
- [ ] **Human-in-the-loop rule suggestions** — Detect recurring patterns in human review comments and propose new repository rules for admin approval.
- [ ] **Export / Import configuration** — Serialize and restore repository review profiles as JSON/YAML.
- [ ] **Repository overview cards** — Display basic health metrics in the dashboard (last build status, open PR count, contributors, last commit date).

---

## ⚪ Won't Have (Out of Scope for MVP / Future Vision)

- [ ] **Interactive Q&A assistant** — Conversational code chat directly over repository files.
- [ ] **Auto-mentioning developers** — Automatically `@mention` code owners or security leads on critical findings.
- [ ] **Auto-approve PRs** — User-configured risk definitions and automatic approval for low-risk pull requests.
- [ ] **Merge-blocking security gate** — Hard block on the merge button when critical vulnerabilities are detected.
- [ ] **One-click agent defaults** — Automated PR fix agents triggered directly from review comments.
- [ ] **Automated project documentation** — Continuously update living documentation based on PR diffs and business changes.
- [ ] **Built-in template library** — Presets shipped with RevGate for common stacks (e.g., Node.js, Java/Spring, Frontend, Backend).
- [ ] **Shadow mode (Dry run)** — Generate review comments only inside the dashboard (without posting to GitHub PRs) to safely calibrate new rules.

---

## Open Design & Architecture Notes

- **Incremental review state:** To avoid re-reading entire PRs and burning tokens on every new commit, persist the `last_reviewed_commit_sha` per PR in PostgreSQL and compare `last_reviewed_commit_sha..head_sha` via the GitHub Compare API on `synchronize` events.
- **Team membership:** RevGate stores no teams; GitHub repository permissions decide who manages a repository (see [ADR 008](docs/decisions/008-github-permissions-instead-of-teams.md)).

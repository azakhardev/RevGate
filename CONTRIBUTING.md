    # Contributing to RevGate

Thank you for your interest in contributing to **RevGate**! Whether you're fixing a bug, improving documentation, or proposing a new feature, your help is appreciated.

## Table of Contents

- [Repository Structure](#repository-structure)
- [Getting Started](#getting-started)
- [Development Workflow](#development-workflow)
- [Commit Messages](#commit-messages)
- [Pull Request Process](#pull-request-process)
- [Reporting Bugs & Feature Requests](#reporting-bugs--feature-requests)
- [License](#license)

## Repository Structure

RevGate is a monorepo containing three main services:

- `apps/web` — Web dashboard & configuration UI (React, TypeScript, Vite)
- `apps/core` — Core orchestration API (Spring Boot, Maven, PostgreSQL)
- `apps/worker` — Asynchronous AI review worker (Node.js, Redis)

## Getting Started

1. **Fork & clone** the repository:

   ```bash
   git clone https://github.com/<your-username>/RevGate.git
   cd RevGate
   ```

2. **Start local infrastructure** (PostgreSQL & Redis):

   ```bash
   docker compose up -d postgres redis
   ```

3. **Run the services** by following the setup instructions in each app's `README.md`:
   - `apps/web/README.md`
   - `apps/core/README.md`
   - `apps/worker/README.md`

## Development Workflow

1. For larger changes or new features, please open an **Issue** first to discuss the approach before investing time in implementation.
2. Create a new branch from `main` using a descriptive name:
   ```bash
   git checkout -b feat/your-feature-name
   # or fix/issue-description, docs/update-readme, ci/update-workflow
   ```
3. Make your changes and keep commits focused and atomic.

## Commit Messages

We follow the [Conventional Commits](https://www.conventionalcommits.org/) specification. Common prefixes include:

- `feat:` — a new feature
- `fix:` — a bug fix
- `docs:` — documentation changes
- `refactor:` — code restructuring without changing behavior
- `test:` — adding or updating tests
- `ci:` — CI/CD workflow changes
- `chore:` — maintenance tasks and dependency updates

_Format:_ `<type>(<issue-code>): <description>`
_Example:_ `feat(E0-1): add repository configuration toggle`

## Pull Request Process

Before opening a Pull Request, please make sure:

- Your code follows the existing conventions in the affected app (`web`, `core`, or `worker`).
- All relevant CI checks pass:
  - `web-check` (for `apps/web`)
  - `core-check` (for `apps/core`)
  - `worker-check` (for `apps/worker`)
- You have added a clear description of **what** changed and **why**. Link any related issue (e.g., `Closes #12`).

## Reporting Bugs & Feature Requests

- **Bugs:** Open an Issue and include steps to reproduce, expected vs. actual behavior, and relevant logs/screenshots.
- **Security vulnerabilities:** Please do **not** report security issues in public Issues. Use GitHub's **Security → Report a vulnerability** (Private vulnerability reporting) instead.

## License

By contributing to RevGate, you agree that your contributions will be licensed under the **MIT License**.

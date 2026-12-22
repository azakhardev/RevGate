# CLAUDE.md — RevGate Web (`apps/web`)

Frontend-specific rules for the React + TypeScript (Vite) dashboard. Always follow the root `CLAUDE.md` first.

## Stack & Key Constraints

- **Framework:** React + TypeScript (Vite).
- **UI & Styling:** Reuse shared design-system components (from `@artemdev04/design-system` package) and existing utility classes instead of creating ad-hoc raw buttons/modals.
- **Data Fetching:** Keep API calls inside a dedicated `src/api/` or service layer (with hooks / TanStack Query if installed). Never put raw `fetch` calls directly inside presentational components or page JSX.

## Security Rules

- **ZERO SECRETS IN `apps/web`:** All `VITE_*` environment variables are bundled into public client-side JavaScript by Vite. Never store API keys, tokens, or database credentials in `apps/web/.env`.
- Rely on backend endpoints (`apps/core`) for GitHub API proxying and sensitive configuration.

## Core Frontend Patterns

- **Opt-In Repository Dashboard:** Combine `GET /api/github/repos` (accessible repos with GitHub App installed) and `GET /api/repositories` (initialized DB records) by `github_repo_id`. Do not assume every repository returned by GitHub exists in the database.
- **Config Hierarchy UI:** Clearly distinguish between inherited defaults (_Global_ / _Team Profile_) and local _Repository Overrides_.

## Commands

- Install: `npm install`
- Dev server: `npm run dev`
- Production build: `npm run build`

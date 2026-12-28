# Web Dashboard (`/apps/web`)

React + TypeScript frontend (Vite) for managing GitHub repositories, AI review configurations, and telemetry.

## Prerequisites

- **Node.js** 20+ (LTS recommended)
- **npm** 10+

## Environment Variables

All variables are optional, public, and applied at build time.

| 1               | Variable                | Default                                               | Purpose |
| :-------------- | :---------------------- | :---------------------------------------------------- | ------- |
| `VITE_API_URL`  | `http://localhost:8080` | URL of the core API                                   |
| `VITE_APP_NAME` | `RevGate`               | Service name on the login page and in the browser tab |

## Getting Started

```bash
# Install dependencies
npm install

# Download latest openapi.json for developement if needed (Start the spring boot first)
curl http://localhost:8080/v3/api-docs -o ../../docs/openapi.json
npm run api:generate

# Run local development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

## Translations

UI texts live in `src/i18n/locales/en.json` and are read with `useTranslation()`. The browser language is used when available, with English as the fallback.

To add a language:

1. Copy `en.json` to `src/i18n/locales/<code>.json` (e.g. `cs.json`) and translate the values, not the keys.
2. Register the file in `src/i18n/index.ts`.

Missing texts fall back to English.

## Project Structure

```text
src/
├── main.tsx                # React entry point (QueryClientProvider, DOM mount)
├── App.tsx                 # Root component and React Router setup
├── layouts/                # Shared page layouts (sidebar, header, auth shell)
├── pages/                  # Route-level folders (container *Page.tsx + page-specific components/)
├── components/             # Shared UI components used across multiple pages
├── api/                    # API client and backend request functions
├── hooks/                  # Custom hooks and TanStack Query hooks
├── i18n/                   # Translations (locales/*.json) and i18next setup
├── types/                  # Shared TypeScript DTOs and interfaces
├── utils/                  # Helper utilities and formatters
└── styles/                 # Global styles (Tailwind CSS + design system layers)
```

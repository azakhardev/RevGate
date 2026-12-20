# AI Worker (`/apps/worker`)

Node.js + TypeScript service responsible for asynchronous pull request analysis, DLP filtering, context assembly, LLM inference, and posting review comments to GitHub.

## Prerequisites

- **Node.js** 20+ (LTS recommended)
- **npm** 10+

## Environment Variables

| Variable | Default | Description                     |
| :------- | :------ | :------------------------------ |
| `PORT`   | `3001`  | Port the HTTP server listens on |

_(Future variables like `OPENAI_API_KEY` and GitHub App credentials will be provided via the root `.env` file.)_

## Getting Started

```bash
# Install dependencies
npm install

# Run in development mode (with hot reload)
npm run dev

# Build TypeScript to JavaScript
npm run build

# Run compiled production build
npm start
```

Health check endpoint: `GET http://localhost:3001/health`

## Project Structure

```text
src/
├── index.ts # HTTP server entry point and health check
├── config/ # Environment configuration and validation
├── services/ # Core services (GitHub client, DLP filter, LLM pipeline)
└── utils/ # Logging and shared helpers
```

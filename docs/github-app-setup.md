# GitHub App Setup (Local Development & Self-Hosting)

RevGate uses a single GitHub App per instance instead of per-repository workflow files. Register the app once under a personal account or organization, then install it on selected repositories.

## 1. Registering the GitHub App

Navigate to **Settings → Developer settings → GitHub Apps → New GitHub App**:

| Setting                                                    | Value (Local Dev)                                                                   |
| :--------------------------------------------------------- | :---------------------------------------------------------------------------------- |
| **Callback URL**                                           | `http://localhost:8080/login/oauth/code/github` (or your configured OAuth redirect) |
| **Request user authorization (OAuth) during installation** | Enabled                                                                             |
| **Webhook**                                                | Disabled in `E1` (enabled in `E2`/`E3` with `smee.io` / `ngrok` or public URL)      |

### Required Permissions (Epic 1 Baseline)

| Permission        | Access       | Purpose                                      |
| :---------------- | :----------- | :------------------------------------------- |
| **Metadata**      | Read-only    | Mandatory baseline for listing repositories  |
| **Contents**      | Read-only    | Reading repository files/context             |
| **Pull requests** | Read & Write | Reading PR diffs and posting inline comments |

_(Note: `Issues` / `Issue comments` permissions and webhook subscriptions are added in later epics for `@bot review` triggers.)_

## 2. Environment Variables (`.env`)

Store the generated credentials in your local `.env` (never commit secrets):

| Variable                  | Description                                                            |
| :------------------------ | :--------------------------------------------------------------------- |
| `GITHUB_APP_ID`           | Numeric App ID from the GitHub App settings page                       |
| `GITHUB_APP_SLUG`         | URL slug of your GitHub App (used to build `/installations/new` links) |
| `GITHUB_CLIENT_ID`        | OAuth Client ID                                                        |
| `GITHUB_CLIENT_SECRET`    | OAuth Client Secret                                                    |
| `GITHUB_PRIVATE_KEY_PATH` | Path to the downloaded `.pem` private key                              |
| `INITIAL_SUPER_ADMINS`    | Comma-separated GitHub logins/IDs granted `SUPER_ADMIN` on first login |

## 3. Diagnostic States (UX & Troubleshooting)

GitHub returns an empty list (`[]`) rather than an error when an app is not installed. Core API surfaces explicit states to the frontend:

| State                       | Meaning                                                                     | Expected UI Behavior                                                                                                            |
| :-------------------------- | :-------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------ |
| `GITHUB_APP_NOT_CONFIGURED` | Required `GITHUB_APP_*` / OAuth variables are missing or invalid            | Show error banner (_"GitHub App is not configured in `.env`"_)                                                                  |
| `GITHUB_APP_NOT_INSTALLED`  | App credentials are valid, but the app has zero installations               | Show empty state with **"Install GitHub App"** button pointing to `https://github.com/apps/{GITHUB_APP_SLUG}/installations/new` |
| `NO_ACCESSIBLE_REPOS`       | App is installed, but the logged-in user lacks access to those repositories | Show _"No accessible repositories found"_ message                                                                               |

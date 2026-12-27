# GitHub App Setup (Local Development & Self-Hosting)

RevGate uses a single GitHub App per instance instead of per-repository workflow files. Register the app once per instance, then install it on selected repositories. Credentials are never shared between instances.

| Owner            | Use for                | Private app can be installed on |
| :--------------- | :--------------------- | :------------------------------ |
| Personal account | Development, solo use  | That account only               |
| Organization     | Teams                  | That organization only          |

## 1. Registering the GitHub App

Navigate to your personal or organization **Settings → Developer settings → GitHub Apps → New GitHub App**:

| Setting                                                    | Value (Local Dev)                                                                   |
| :--------------------------------------------------------- | :---------------------------------------------------------------------------------- |
| **Callback URL**                                           | `http://localhost:8080/login/oauth2/code/github`                                    |
| **Expire user authorization tokens**                       | Enabled                                                                             |
| **Request user authorization (OAuth) during installation** | Disabled (login starts from the dashboard, so the OAuth `state` can be verified)    |
| **Setup URL**                                              | `http://localhost:5173`                                                             |
| **Webhook**                                                | Disabled in `E1` (enabled in `E2`/`E3` with `smee.io` / `ngrok` or public URL)      |
| **Where can this GitHub App be installed?**                | Only on this account (private app)                                                  |

### Required Permissions (Epic 1 Baseline)

| Permission        | Access       | Purpose                                      |
| :---------------- | :----------- | :------------------------------------------- |
| **Metadata**      | Read-only    | Mandatory baseline for listing repositories  |
| **Contents**      | Read-only    | Reading repository files/context             |
| **Pull requests** | Read & Write | Reading PR diffs and posting inline comments |

_(Note: `Issues` / `Issue comments` permissions and webhook subscriptions are added in later epics for `@bot review` triggers.)_

After creating the app, generate a client secret and a private key, then use **Install App** to select repositories.

## 2. Environment Variables (`.env`)

Store the generated credentials in the file for the way you run RevGate (never commit secrets). If you use both, set them in both:

- **Docker Compose:** root `.env`
- **Local development:** `apps/core/.env`

| Variable                  | Description                                                            |
| :------------------------ | :--------------------------------------------------------------------- |
| `GITHUB_APP_ID`           | Numeric App ID from the GitHub App settings page                       |
| `GITHUB_APP_SLUG`         | URL slug of your GitHub App (used to build `/installations/new` links) |
| `GITHUB_CLIENT_ID`        | OAuth Client ID                                                        |
| `GITHUB_CLIENT_SECRET`    | OAuth Client Secret                                                    |
| `GITHUB_PRIVATE_KEY_PATH` | Absolute host path to the `.pem` private key, with forward slashes     |
| `INITIAL_SUPER_ADMINS`    | Comma-separated GitHub logins/IDs granted `SUPER_ADMIN` on first login |

### Private Key

- Keep the `.pem` outside the repository. Docker Compose mounts it read-only at `/run/secrets/github-app.pem`.
- **Lost key:** generate a new one in the app settings, update the path, restart `core`, and delete the old key. Installations and data are unaffected.
- **Leaked key:** do the same immediately; anyone holding the key can act as the app.

## 3. Diagnostic States (UX & Troubleshooting)

GitHub returns an empty list (`[]`) rather than an error when an app is not installed. Core API surfaces explicit states to the frontend:

`GET /api/github-app/status` (public, cached for 1 minute) signs in to GitHub as the app and returns:

| Field             | Meaning                                                                                                             |
| :---------------- | :------------------------------------------------------------------------------------------------------------------ |
| `configured`      | All variables are set; GitHub accepts the App ID and private key, and the slug and Client ID match the app          |
| `installed`       | At least one active installation exists (`null` when unknown)                                                       |
| `githubAvailable` | `false` when GitHub could not be reached; `configured` then only means the variables are set and the key is readable |
| `appSlug`         | Configured slug, or `null`                                                                                          |

- The `core` log names the variable that is missing or invalid, never its value.
- `GITHUB_CLIENT_SECRET` is only checked for presence; a wrong value surfaces at login.

| State                       | Meaning                                                                     | Expected UI Behavior                                                                                                            |
| :-------------------------- | :-------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------ |
| `GITHUB_APP_NOT_CONFIGURED` | Required `GITHUB_APP_*` / OAuth variables are missing or invalid            | Show error banner (_"GitHub App is not configured in `.env`"_)                                                                  |
| `GITHUB_APP_NOT_INSTALLED`  | App credentials are valid, but the app has zero installations               | Show empty state with **"Install GitHub App"** button pointing to `https://github.com/apps/{GITHUB_APP_SLUG}/installations/new` |
| `NO_ACCESSIBLE_REPOS`       | App is installed, but the logged-in user lacks access to those repositories | Show _"No accessible repositories found"_ message                                                                               |

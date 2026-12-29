-- GitHub tokens of logged-in users, encrypted by core; the row is deleted on logout
CREATE TABLE github_tokens (
    user_id                 BIGINT PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    access_token            TEXT NOT NULL,
    -- NULL when the GitHub App issues tokens that do not expire
    access_token_expires_at TIMESTAMPTZ,
    refresh_token           TEXT
);

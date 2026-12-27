CREATE TABLE users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    github_id     BIGINT       NOT NULL UNIQUE,
    login         VARCHAR(255) NOT NULL,
    avatar_url    VARCHAR(512),
    email         VARCHAR(320),
    role          VARCHAR(32)  NOT NULL DEFAULT 'USER'
        CHECK (role IN ('SUPER_ADMIN', 'TEAM_ADMIN', 'USER')),
    state         VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE'
        CHECK (state IN ('ACTIVE', 'DISABLED')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    last_login_at TIMESTAMPTZ
);

-- Session cookies carry this number; logout increases it, which invalidates all earlier cookies
ALTER TABLE users ADD COLUMN session_version INTEGER NOT NULL DEFAULT 0;

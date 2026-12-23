-- GraveClient D1 schema (free tier)
-- Zero accounts, zero passwords, zero emails, zero analytics.

CREATE TABLE IF NOT EXISTS equipped (
    uuid TEXT PRIMARY KEY,
    equipped_json TEXT NOT NULL,
    updated_at INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS rate_limits (
    uuid TEXT PRIMARY KEY,
    window_start INTEGER NOT NULL,
    count INTEGER NOT NULL
);

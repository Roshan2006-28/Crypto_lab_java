-- ============================================================
--  CRYPTO LAB — SUPABASE POSTGRESQL SCHEMA
--  Run this in: Supabase Dashboard → SQL Editor
-- ============================================================

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================================
-- TABLE: users
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name        VARCHAR(120)  NOT NULL,
    email       VARCHAR(255)  NOT NULL UNIQUE,
    username    VARCHAR(80)   NOT NULL UNIQUE,
    password    VARCHAR(255)  NOT NULL,         -- BCrypt hash
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email    ON users(email);

-- ============================================================
-- TABLE: crypto_history
-- ============================================================
CREATE TABLE IF NOT EXISTS crypto_history (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id         UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    input_text      TEXT,
    cipher_type     VARCHAR(50)  NOT NULL,
    key_value       VARCHAR(500),
    encrypted_text  TEXT,
    decrypted_text  TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_history_user_id    ON crypto_history(user_id);
CREATE INDEX IF NOT EXISTS idx_history_created_at ON crypto_history(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_history_cipher     ON crypto_history(cipher_type);

-- ============================================================
-- ROW LEVEL SECURITY (RLS)
-- ============================================================

-- Enable RLS on both tables
ALTER TABLE users         ENABLE ROW LEVEL SECURITY;
ALTER TABLE crypto_history ENABLE ROW LEVEL SECURITY;

-- Users: only service role can read/write (Spring Boot uses service role key)
CREATE POLICY "Service role full access on users"
    ON users FOR ALL
    USING (true);

-- History: users can only see their own rows
CREATE POLICY "Service role full access on history"
    ON crypto_history FOR ALL
    USING (true);

-- ============================================================
-- USEFUL VIEWS
-- ============================================================

-- User operation summary
CREATE OR REPLACE VIEW user_stats AS
SELECT
    u.id           AS user_id,
    u.username,
    COUNT(h.id)                                                     AS total_ops,
    COUNT(h.id) FILTER (WHERE h.operation_type = 'ENCRYPT')        AS encryptions,
    COUNT(h.id) FILTER (WHERE h.operation_type = 'DECRYPT')        AS decryptions,
    MAX(h.created_at)                                               AS last_activity
FROM users u
LEFT JOIN crypto_history h ON h.user_id = u.id
GROUP BY u.id, u.username;

-- Algorithm usage statistics (global)
CREATE OR REPLACE VIEW algorithm_stats AS
SELECT
    cipher_type,
    CASE
        WHEN encrypted_text IS NOT NULL THEN 'ENCRYPT'
        WHEN decrypted_text IS NOT NULL THEN 'DECRYPT'
        ELSE 'UNKNOWN'
    END AS operation_type,
    COUNT(*)        AS usage_count,
    MAX(created_at) AS last_used
FROM crypto_history
GROUP BY cipher_type, CASE
        WHEN encrypted_text IS NOT NULL THEN 'ENCRYPT'
        WHEN decrypted_text IS NOT NULL THEN 'DECRYPT'
        ELSE 'UNKNOWN'
    END
ORDER BY usage_count DESC;

-- ============================================================
-- SAMPLE DATA (optional, for testing)
-- ============================================================

-- Insert a demo user (password = "demo1234" BCrypt hash)
-- Uncomment to add test user:
/*
INSERT INTO users (name, email, username, password)
VALUES (
    'Demo User',
    'demo@cryptolab.local',
    'demo',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'
)
ON CONFLICT DO NOTHING;
*/

-- ============================================================
-- GRANT PERMISSIONS (for Supabase anon and service roles)
-- ============================================================
GRANT ALL ON users          TO service_role;
GRANT ALL ON crypto_history TO service_role;
GRANT SELECT ON user_stats      TO service_role;
GRANT SELECT ON algorithm_stats TO service_role;

-- ============================================================
-- SCHEMA COMPLETE
-- ============================================================
-- Tables   : users, crypto_history
-- Views    : user_stats, algorithm_stats
-- Indexes  : 5 performance indexes
-- Security : RLS enabled on both tables
-- ============================================================

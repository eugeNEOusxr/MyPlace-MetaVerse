-- DQ Dating Platform - Database Schema
-- Generated: 2025-10-29

-- Table: API Keys
CREATE TABLE api_keys (
    id SERIAL PRIMARY KEY,
    key VARCHAR(64) UNIQUE NOT NULL,
    owner VARCHAR(255) NOT NULL,
    tier VARCHAR(20) NOT NULL CHECK (tier IN ('FREE', 'PRO', 'ENTERPRISE')),
    rate_limit INTEGER NOT NULL DEFAULT 100,
    credits INTEGER NOT NULL DEFAULT 1000,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true
);

-- Table: Skeleton Cache
CREATE TABLE skeleton_cache (
    id SERIAL PRIMARY KEY,
    user_id VARCHAR(255),
    age INTEGER NOT NULL,
    height REAL NOT NULL,
    weight REAL NOT NULL,
    skeleton_data JSONB NOT NULL,
    health_score REAL NOT NULL,
    build_type VARCHAR(20) NOT NULL,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: API Usage Logs
CREATE TABLE api_logs (
    id SERIAL PRIMARY KEY,
    api_key VARCHAR(64) NOT NULL,
    endpoint VARCHAR(255) NOT NULL,
    method VARCHAR(10) NOT NULL,
    status_code INTEGER NOT NULL,
    latency_ms REAL NOT NULL,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: Users
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    username VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    age INTEGER,
    height REAL,
    weight REAL,
    skeleton_id INTEGER REFERENCES skeleton_cache(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

-- Indexes for performance
CREATE INDEX idx_api_keys_key ON api_keys(key);
CREATE INDEX idx_api_keys_owner ON api_keys(owner);
CREATE INDEX idx_skeleton_cache_user ON skeleton_cache(user_id);
CREATE INDEX idx_api_logs_key ON api_logs(api_key);
CREATE INDEX idx_api_logs_timestamp ON api_logs(timestamp);
CREATE INDEX idx_users_email ON users(email);

-- Insert demo API key for testing
INSERT INTO api_keys (key, owner, tier, rate_limit, credits) VALUES
    ('sk_test_demo_1234567890abcdef', 'jeremy@dqdating.com', 'ENTERPRISE', 10000, 999999);

COMMENT ON TABLE api_keys IS 'Stores API authentication keys and usage quotas';
COMMENT ON TABLE skeleton_cache IS 'Caches generated skeletons to avoid recomputation';
COMMENT ON TABLE api_logs IS 'Tracks all API requests for analytics and billing';
COMMENT ON TABLE users IS 'DQ Dating user profiles';

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    login VARCHAR(30) NOT NULL UNIQUE
        CHECK (length(login) BETWEEN 10 AND 30),
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'USER'))
);

CREATE TABLE IF NOT EXISTS otp_config (
    config_key CHAR(1) NOT NULL DEFAULT 'X' PRIMARY KEY CHECK (config_key = 'X'),
    code_length INT NOT NULL CHECK (code_length BETWEEN 4 AND 10),
    expiration_seconds INT NOT NULL CHECK (expiration_seconds BETWEEN 60 AND 3600)
);

INSERT INTO otp_config (config_key, code_length, expiration_seconds)
VALUES ('X', 6, 300)
ON CONFLICT (config_key) DO NOTHING;

CREATE TABLE IF NOT EXISTS otp_codes (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    operation_id VARCHAR(50) NOT NULL,
    code VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'EXPIRED', 'USED')),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_otp_user_id ON otp_codes(user_id);
CREATE INDEX IF NOT EXISTS idx_otp_operation_id ON otp_codes(operation_id);
CREATE INDEX IF NOT EXISTS idx_otp_status ON otp_codes(status);

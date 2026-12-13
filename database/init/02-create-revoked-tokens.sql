CREATE TABLE revoked_tokens (
    jti UUID PRIMARY KEY,

    user_id BIGINT NOT NULL,

    expires_at TIMESTAMPTZ NOT NULL,

    revoked_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_revoked_tokens_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_revoked_tokens_expires_at
    ON revoked_tokens(expires_at);

CREATE INDEX idx_revoked_tokens_user_id
    ON revoked_tokens(user_id);
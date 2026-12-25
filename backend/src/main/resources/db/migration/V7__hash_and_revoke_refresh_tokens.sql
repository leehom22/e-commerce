ALTER TABLE refresh_token
    ADD COLUMN token_hash VARCHAR(64) NULL AFTER token;

UPDATE refresh_token
SET token_hash = SHA2(token, 256);

ALTER TABLE refresh_token
    DROP INDEX uk_refresh_token_token,
    DROP COLUMN token,
    MODIFY COLUMN token_hash VARCHAR(64) NOT NULL,
    ADD COLUMN revoked_at DATETIME(6) NULL,
    ADD CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash);

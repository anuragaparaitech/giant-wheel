-- V4: Email Verification and Password Reset

ALTER TABLE users
ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE;

-- OTP Verification Table

CREATE TABLE otp_verifications (

    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    user_id BIGINT NOT NULL,

    otp_hash VARCHAR(255) NOT NULL,

    purpose VARCHAR(30) NOT NULL,

    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,

    attempts INTEGER NOT NULL DEFAULT 0,

    consumed_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_otp_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_otp_purpose
        CHECK (purpose IN (
            'EMAIL_VERIFICATION',
            'PASSWORD_RESET'
        )),

    CONSTRAINT chk_otp_attempts
        CHECK (attempts BETWEEN 0 AND 5),

    CONSTRAINT chk_otp_expiry
        CHECK (expires_at > created_at)
);

CREATE INDEX idx_otp_user_purpose
ON otp_verifications(user_id, purpose, created_at DESC);

CREATE UNIQUE INDEX uq_active_otp
ON otp_verifications(user_id, purpose)
WHERE consumed_at IS NULL;

-- Password Reset Tokens

CREATE TABLE password_reset_tokens (

    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    user_id BIGINT NOT NULL,

    token_hash VARCHAR(255) NOT NULL UNIQUE,

    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,

    consumed_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reset_token_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_reset_token_expiry
        CHECK (expires_at > created_at)
);

CREATE INDEX idx_reset_token_user
ON password_reset_tokens(user_id);
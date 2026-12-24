-- V3: Campaign Round Timer and Entry Locking

ALTER TABLE campaigns
    ADD COLUMN round_duration_seconds INTEGER NOT NULL DEFAULT 10,
    ADD COLUMN round_started_at TIMESTAMP,
    ADD COLUMN round_ends_at TIMESTAMP,
    ADD COLUMN entries_locked BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE campaigns
    ADD CONSTRAINT chk_round_duration
    CHECK (round_duration_seconds > 0);

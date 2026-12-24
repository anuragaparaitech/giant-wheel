-- V6: Campaign Round History and Winner Draw

-- 1. Store every campaign round separately.
CREATE TABLE campaign_rounds (
    id BIGSERIAL PRIMARY KEY,
    campaign_id BIGINT NOT NULL,
    round_number INTEGER NOT NULL,
    started_at TIMESTAMP NOT NULL,
    ends_at TIMESTAMP NOT NULL,
    ended_at TIMESTAMP,
    round_status VARCHAR(30) NOT NULL DEFAULT 'RUNNING',
    entries_locked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_campaign_round_campaign
        FOREIGN KEY (campaign_id) REFERENCES campaigns(id),

    CONSTRAINT uq_campaign_round_number
        UNIQUE (campaign_id, round_number),

    CONSTRAINT chk_campaign_round_number
        CHECK (round_number > 0),

    CONSTRAINT chk_campaign_round_status
        CHECK (round_status IN ('RUNNING', 'LOCKED', 'DRAWN', 'CANCELLED'))
);

-- 2. Add round reference to participations.
ALTER TABLE participations
    ADD COLUMN round_id BIGINT;

-- 3. Reconstruct the latest available round for existing campaigns.
INSERT INTO campaign_rounds (
    campaign_id,
    round_number,
    started_at,
    ends_at,
    ended_at,
    round_status,
    entries_locked
)
SELECT
    id,
    1,
    round_started_at,
    round_ends_at,
    CASE
        WHEN entries_locked THEN round_ends_at
        ELSE NULL
    END,
    CASE
        WHEN status = 'CANCELLED' THEN 'CANCELLED'
        WHEN entries_locked THEN 'LOCKED'
        ELSE 'RUNNING'
    END,
    entries_locked
FROM campaigns
WHERE round_started_at IS NOT NULL
  AND round_ends_at IS NOT NULL;

-- 4. Link existing participations only when their timestamps
-- fall inside the reconstructed round.
UPDATE participations p
SET round_id = cr.id
FROM campaign_rounds cr
WHERE p.campaign_id = cr.campaign_id
  AND p.created_at >= cr.started_at
  AND p.created_at <= cr.ends_at;

ALTER TABLE participations
    ADD CONSTRAINT fk_participation_round
    FOREIGN KEY (round_id) REFERENCES campaign_rounds(id);

CREATE INDEX idx_participation_round
    ON participations(round_id);

-- 5. Store one winner per round.
CREATE TABLE winners (
    id BIGSERIAL PRIMARY KEY,
    round_id BIGINT NOT NULL,
    campaign_id BIGINT NOT NULL,
    participation_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    payment_id BIGINT NOT NULL,
    selected_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_winner_round
        FOREIGN KEY (round_id) REFERENCES campaign_rounds(id),

    CONSTRAINT fk_winner_campaign
        FOREIGN KEY (campaign_id) REFERENCES campaigns(id),

    CONSTRAINT fk_winner_participation
        FOREIGN KEY (participation_id) REFERENCES participations(id),

    CONSTRAINT fk_winner_user
        FOREIGN KEY (user_id) REFERENCES users(id),

    CONSTRAINT fk_winner_payment
        FOREIGN KEY (payment_id) REFERENCES payments(id),

    CONSTRAINT uq_winner_per_round
        UNIQUE (round_id),

    CONSTRAINT uq_winner_participation
        UNIQUE (participation_id),

    CONSTRAINT uq_winner_payment
        UNIQUE (payment_id)
);

CREATE INDEX idx_campaign_rounds_campaign
    ON campaign_rounds(campaign_id);

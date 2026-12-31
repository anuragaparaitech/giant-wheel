ALTER TABLE campaigns
    ADD COLUMN winner_participation_id BIGINT REFERENCES participations(id),
    ADD COLUMN drawn_at TIMESTAMPTZ;
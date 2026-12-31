CREATE TABLE participations (
    id          BIGSERIAL PRIMARY KEY,
    campaign_id BIGINT       NOT NULL REFERENCES campaigns(id),
    user_id     BIGINT       NOT NULL REFERENCES users(id),
    tier        INTEGER      NOT NULL CHECK (tier IN (1, 50, 100)),
    weight      NUMERIC(4,1) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL,
    UNIQUE (campaign_id, user_id)
);
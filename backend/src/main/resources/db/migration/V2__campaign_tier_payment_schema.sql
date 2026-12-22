
-- V2: Campaign and Contribution Tier Tables

CREATE TABLE campaigns (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    target_amount NUMERIC(12,2) NOT NULL DEFAULT 10000,
    collected_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    start_date DATE,
    end_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_campaign_target
        CHECK (target_amount > 0),

    CONSTRAINT chk_campaign_collected
        CHECK (collected_amount >= 0)
);

CREATE TABLE contribution_tiers (
    id BIGSERIAL PRIMARY KEY,
    amount NUMERIC(12,2) NOT NULL UNIQUE,
    color VARCHAR(30) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_tier_amount
        CHECK (amount IN (1, 50, 100))
);




-- Participation Table

CREATE TABLE participations (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    campaign_id BIGINT NOT NULL,
    tier_id BIGINT NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_participation_user
    FOREIGN KEY (user_id) REFERENCES users(id),
    
    CONSTRAINT fk_participation_campaign
        FOREIGN KEY (campaign_id) REFERENCES campaigns(id),

    CONSTRAINT fk_participation_tier
        FOREIGN KEY (tier_id) REFERENCES contribution_tiers(id),

    CONSTRAINT chk_participation_amount
        CHECK (amount IN (1, 50, 100))
);

-- Payment Table

CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    participation_id BIGINT NOT NULL,
    transaction_id VARCHAR(150) UNIQUE,
    amount NUMERIC(12,2) NOT NULL,
    payment_method VARCHAR(30),
    payment_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_payment_participation
        FOREIGN KEY (participation_id) REFERENCES participations(id),

    CONSTRAINT chk_payment_amount
        CHECK (amount > 0)
);

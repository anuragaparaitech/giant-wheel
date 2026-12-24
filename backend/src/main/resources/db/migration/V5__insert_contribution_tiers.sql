-- V5: Insert default contribution tiers

INSERT INTO contribution_tiers (amount, color, is_active)
VALUES
    (1.00, 'BLUE', TRUE),
    (50.00, 'GREEN', TRUE),
    (100.00, 'RED', TRUE)
ON CONFLICT (amount) DO NOTHING;

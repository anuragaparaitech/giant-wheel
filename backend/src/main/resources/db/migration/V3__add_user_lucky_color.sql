-- V3: Add lucky color preference to users

ALTER TABLE users
ADD COLUMN lucky_color VARCHAR(7);

ALTER TABLE users
ADD CONSTRAINT chk_user_lucky_color
CHECK (
    lucky_color IS NULL
    OR lucky_color ~ '^#[0-9A-Fa-f]{6}$'
);
-- V7: Enforce one payment record per participation.

ALTER TABLE payments
ADD CONSTRAINT uq_payment_participation
UNIQUE (participation_id);

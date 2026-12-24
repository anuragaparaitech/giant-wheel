-- V4: Razorpay Payment Support

ALTER TABLE payments
    ADD COLUMN razorpay_order_id VARCHAR(100),
    ADD COLUMN captured_at TIMESTAMP;

ALTER TABLE payments
    ADD CONSTRAINT uq_payments_razorpay_order_id
    UNIQUE (razorpay_order_id);

CREATE TABLE payment_webhook_events (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR(150) NOT NULL UNIQUE,
    event_type VARCHAR(100) NOT NULL,
    razorpay_order_id VARCHAR(100),
    received_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP
);

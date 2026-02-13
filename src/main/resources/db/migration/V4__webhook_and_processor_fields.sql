-- Account: processor id for CVV webhook mapping
ALTER TABLE account ADD COLUMN processor_account_id VARCHAR(255) NULL;

-- Credit card: processor id and CVV expiration from processor webhook
ALTER TABLE credit_card ADD COLUMN processor_card_id VARCHAR(255) NULL;
ALTER TABLE credit_card ADD COLUMN cvv_expiration_time TIMESTAMP NULL;

-- Delivery status: optional fields from transport webhook
ALTER TABLE credit_card_delivery_status ADD COLUMN return_reason VARCHAR(255) NULL;
ALTER TABLE credit_card_delivery_status ADD COLUMN delivery_address VARCHAR(512) NULL;

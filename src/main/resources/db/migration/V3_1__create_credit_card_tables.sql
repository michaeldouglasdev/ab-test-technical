-- Credit card and delivery tables (required before V4 alters them)
CREATE TABLE credit_card (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    number VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    expiration_date VARCHAR(255) NOT NULL,
    cvv VARCHAR(255) NOT NULL,
    valid BOOLEAN NOT NULL,
    physical BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'BLOCKED',
    CONSTRAINT fk_credit_card_customer FOREIGN KEY (customer_id) REFERENCES customer(id),
    CONSTRAINT fk_credit_card_account FOREIGN KEY (account_id) REFERENCES account(id)
);

CREATE TABLE credit_card_delivery (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    credit_card_id BIGINT NOT NULL UNIQUE,
    tracking_code VARCHAR(255) NOT NULL,
    CONSTRAINT fk_delivery_credit_card FOREIGN KEY (credit_card_id) REFERENCES credit_card(id)
);

CREATE TABLE credit_card_delivery_status (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    delivery_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_status_delivery FOREIGN KEY (delivery_id) REFERENCES credit_card_delivery(id)
);

CREATE INDEX idx_credit_card_account ON credit_card(account_id);
CREATE INDEX idx_credit_card_customer ON credit_card(customer_id);
CREATE INDEX idx_delivery_status_delivery ON credit_card_delivery_status(delivery_id);

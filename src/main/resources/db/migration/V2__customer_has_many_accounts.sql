-- Add customer_id to account (nullable first for backfill)
ALTER TABLE account ADD COLUMN customer_id BIGINT NULL;

-- Backfill: each account gets the customer that currently points to it
UPDATE account a
INNER JOIN customer c ON c.account_id = a.id
SET a.customer_id = c.id;

-- Enforce NOT NULL and FK on account
ALTER TABLE account
    MODIFY customer_id BIGINT NOT NULL,
    ADD CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) REFERENCES customer(id);

-- Drop FK and column on customer (UNIQUE on account_id goes away with the column)
ALTER TABLE customer DROP FOREIGN KEY fk_customer_account;
ALTER TABLE customer DROP COLUMN account_id;

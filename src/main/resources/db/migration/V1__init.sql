-- V1__init.sql

DROP TABLE IF EXISTS transaction_log;
DROP TABLE IF EXISTS account;

CREATE TABLE account
(
    id         BIGSERIAL PRIMARY KEY,
    owner_name VARCHAR(255)   NOT NULL,
    balance    NUMERIC(19, 2) NOT NULL CHECK (balance >= 0)
);

CREATE TABLE transaction_log
(
    id              BIGSERIAL PRIMARY KEY,
    from_account_id BIGINT                   NOT NULL REFERENCES account (id),
    to_account_id   BIGINT                   NOT NULL REFERENCES account (id),
    amount          NUMERIC(19, 2)           NOT NULL CHECK (amount > 0),
    status          VARCHAR(20)              NOT NULL, -- 'SUCCESS' / 'FAILED'
    error_message   TEXT,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Test data
INSERT INTO account (owner_name, balance)
VALUES ('Alice', 1000.00),
       ('Bob', 500.00);

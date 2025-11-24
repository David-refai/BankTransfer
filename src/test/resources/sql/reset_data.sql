TRUNCATE TABLE transaction_log, account RESTART IDENTITY CASCADE;

INSERT INTO account (owner_name, balance)
VALUES
    ('Alice', 1000.00),
    ('Bob',   500.00);

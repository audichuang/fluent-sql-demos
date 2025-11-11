-- Update account in MySQL
UPDATE accounts
SET balance = :balance,
    account_type = :accountType,
    updated_at = CURRENT_TIMESTAMP
WHERE account_id = :accountId

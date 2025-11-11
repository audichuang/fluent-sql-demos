-- Find account by ID in MySQL
SELECT
    account_id,
    balance,
    account_type,
    user_id,
    created_at,
    updated_at
FROM accounts
WHERE account_id = :accountId

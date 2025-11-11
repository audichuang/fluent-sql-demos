-- Find all accounts in MySQL
SELECT
    account_id,
    balance,
    account_type,
    user_id,
    created_at,
    updated_at
FROM accounts
ORDER BY created_at DESC

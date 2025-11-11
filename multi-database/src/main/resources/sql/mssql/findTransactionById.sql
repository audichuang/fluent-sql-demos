-- Find transaction by ID in SQL Server
SELECT
    transaction_id,
    user_id,
    account_id,
    amount,
    transaction_type,
    created_at
FROM transactions
WHERE transaction_id = :transactionId

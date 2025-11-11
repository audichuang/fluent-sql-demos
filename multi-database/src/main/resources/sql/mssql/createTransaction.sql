-- Create transaction in SQL Server
INSERT INTO transactions (user_id, account_id, amount, transaction_type, created_at)
VALUES (:userId, :accountId, :amount, :transactionType, GETDATE())

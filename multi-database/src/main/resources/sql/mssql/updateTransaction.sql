-- Update transaction in SQL Server
UPDATE transactions
SET amount = :amount,
    transaction_type = :transactionType
WHERE transaction_id = :transactionId

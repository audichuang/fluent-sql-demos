-- Create account in MySQL
INSERT INTO accounts (balance, account_type, user_id, created_at, updated_at)
VALUES (:balance, :accountType, :userId, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)

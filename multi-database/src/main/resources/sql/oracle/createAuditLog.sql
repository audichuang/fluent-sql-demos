-- Create audit log in Oracle
INSERT INTO audit_log (operation, details, user_id, account_id, created_at)
VALUES (:operation, :details, :userId, :accountId, CURRENT_TIMESTAMP)

-- Find all audit logs in Oracle
SELECT
    log_id,
    operation,
    details,
    user_id,
    account_id,
    created_at
FROM audit_log
ORDER BY created_at DESC

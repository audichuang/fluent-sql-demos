-- Find audit log by ID in Oracle
SELECT
    log_id,
    operation,
    details,
    user_id,
    account_id,
    created_at
FROM audit_log
WHERE log_id = :logId

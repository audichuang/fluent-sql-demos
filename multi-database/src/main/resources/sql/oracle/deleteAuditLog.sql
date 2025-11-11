-- Delete audit log in Oracle
DELETE FROM audit_log
WHERE log_id = :logId

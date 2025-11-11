-- ORDER BY 測試 SQL
-- 用於測試 ORDER BY sanitization 和安全性

SELECT
    user_id,
    user_name,
    email_address,
    created_at
FROM test_users
WHERE is_active = true
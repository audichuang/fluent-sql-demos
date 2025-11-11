-- 分頁測試 SQL
-- 用於測試 COUNT SQL 的參數化分頁移除功能

SELECT
    user_id::varchar as id_str,
    user_name,
    email_address,
    created_at::date as created_date,
    age_years
FROM test_users
WHERE 1=1
    [AND user_name ILIKE :searchTerm]
    [AND created_at >= :fromDate::timestamp]
ORDER BY user_id DESC
LIMIT :limit OFFSET :offset
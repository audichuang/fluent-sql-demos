-- 動態條件測試 SQL
-- 用於測試 LEGACY 與 ENHANCED 模式的條件處理

SELECT
    user_id,
    user_name as name,
    email_address,
    age_years,
    is_active,
    created_at,
    updated_at
FROM test_users
WHERE 1=1
    [AND user_name LIKE :name]
    [AND age_years >= :minAge]
    [AND age_years <= :maxAge]
    [AND is_active = :active]
    [AND user_id IN (:userIds)]
    [AND email_address IS NOT NULL]
ORDER BY :ORDER_BY
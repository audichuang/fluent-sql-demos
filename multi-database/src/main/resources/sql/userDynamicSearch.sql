-- 動態用戶查詢 SQL
-- 支援多個可選條件的用戶搜尋功能
SELECT
    id,
    username,
    email,
    full_name,
    age,
    is_active,
    balance,
    created_at,
    updated_at
FROM users
WHERE 1=1
    [AND username LIKE :username]
    [AND email LIKE :email]
    [AND full_name LIKE :fullName]
    [AND age >= :minAge]
    [AND age <= :maxAge]
    [AND is_active = :isActive]
    [AND balance >= :minBalance]
    [AND balance <= :maxBalance]
    [AND DATE(created_at) >= :createdAfter]
    [AND DATE(created_at) <= :createdBefore]
ORDER BY created_at DESC
LIMIT 100
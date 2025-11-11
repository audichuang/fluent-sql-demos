SELECT
    user_id,
    user_name,
    email_address,
    age_years,
    is_active,
    created_at
FROM users
WHERE 1=1
    [AND user_name ILIKE CONCAT('%', :userName, '%')]
    [AND email_address ILIKE CONCAT('%', :emailAddress, '%')]
    [AND is_active = :isActive]
    [AND age_years >= :minAge]
    [AND age_years <= :maxAge]
ORDER BY user_id DESC

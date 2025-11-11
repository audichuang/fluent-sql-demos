SELECT
    user_id,
    user_name,
    email_address,
    age_years,
    is_active,
    created_at
FROM users
WHERE user_id = :userId

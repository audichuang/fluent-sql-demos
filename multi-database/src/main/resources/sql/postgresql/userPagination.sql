SELECT
    user_id,
    user_name,
    email_address,
    age_years,
    is_active,
    created_at,
    updated_at
FROM test_users
ORDER BY user_id DESC
LIMIT :limit OFFSET :offset
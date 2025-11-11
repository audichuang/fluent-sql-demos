-- Find all users in PostgreSQL
SELECT
    user_id,
    user_name,
    email,
    age,
    is_active,
    created_at,
    updated_at
FROM users
ORDER BY created_at DESC

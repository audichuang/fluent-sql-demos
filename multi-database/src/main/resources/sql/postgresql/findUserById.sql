-- Find user by ID in PostgreSQL
SELECT
    user_id,
    user_name,
    email,
    age,
    is_active,
    created_at,
    updated_at
FROM users
WHERE user_id = :userId

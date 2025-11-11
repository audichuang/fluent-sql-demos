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
ORDER BY id
LIMIT 3
SELECT
    id,
    username,
    email,
    full_name,
    age,
    is_active,
    balance,
    created_at,
    updated_at,
    description
FROM users
WHERE id = :userId
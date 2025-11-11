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
WHERE 1=1
[AND is_active = :isActive]
[AND age >= :minAge]
[AND age <= :maxAge]
[AND username LIKE :usernameLike]
[AND email LIKE :emailLike]
-- Update user in PostgreSQL
UPDATE users
SET user_name = :userName,
    email = :email,
    age = :age,
    is_active = :isActive,
    updated_at = CURRENT_TIMESTAMP
WHERE user_id = :userId

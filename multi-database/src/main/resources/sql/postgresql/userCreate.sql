INSERT INTO test_users (
    user_name,
    email_address,
    age_years,
    is_active,
    created_at,
    updated_at
) VALUES (
    :username,
    :email,
    :age,
    :isActive,
    :createdAt,
    :updatedAt
) RETURNING user_id
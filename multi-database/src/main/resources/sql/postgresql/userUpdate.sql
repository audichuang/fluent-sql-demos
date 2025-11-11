UPDATE test_users
SET
    [user_name = :username,]
    [email_address = :email,]
    [age_years = :age,]
    [is_active = :isActive,]
    updated_at = :updatedAt
WHERE user_id = :userId
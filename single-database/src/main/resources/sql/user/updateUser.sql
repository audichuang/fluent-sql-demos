UPDATE users
SET user_name = :userName,
    email_address = :emailAddress,
    age_years = :ageYears,
    is_active = :isActive
WHERE user_id = :userId

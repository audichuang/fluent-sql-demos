INSERT INTO users (user_name, email_address, age_years, is_active)
VALUES (:userName, :emailAddress, :ageYears, COALESCE(:isActive, true))

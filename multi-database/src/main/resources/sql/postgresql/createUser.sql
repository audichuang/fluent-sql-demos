-- Create user in PostgreSQL
INSERT INTO users (user_name, email, age, is_active, created_at, updated_at)
VALUES (:userName, :email, :age, :isActive, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)

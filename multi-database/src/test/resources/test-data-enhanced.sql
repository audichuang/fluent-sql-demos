-- 增強測試資料
-- 為 FluentSQL 模式測試提供豐富的測試資料

-- 確保 test_users 表存在並清空
DROP TABLE IF EXISTS test_users CASCADE;

-- 創建 test_users 表
CREATE TABLE test_users (
    user_id BIGSERIAL PRIMARY KEY,
    user_name VARCHAR(100) NOT NULL,
    email_address VARCHAR(200),
    age_years INTEGER,
    is_active BOOLEAN DEFAULT true,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 插入基本測試用戶
INSERT INTO test_users (user_name, email_address, age_years, is_active, status) VALUES
('John Doe', 'john.doe@example.com', 25, true, 'ACTIVE'),
('Jane Smith', 'jane.smith@example.com', 30, true, 'ACTIVE'),
('Bob Johnson', 'bob.johnson@example.com', 35, false, 'INACTIVE'),
('Alice Brown', 'alice.brown@example.com', 28, true, 'ACTIVE'),
('Charlie Wilson', 'charlie.wilson@example.com', 40, true, 'ACTIVE'),
('Diana Prince', 'diana.prince@example.com', 32, true, 'ACTIVE'),
('Eve Adams', 'eve.adams@example.com', 27, false, 'SUSPENDED'),
('Frank Miller', 'frank.miller@example.com', 45, true, 'ACTIVE'),
('Grace Lee', 'grace.lee@example.com', 23, true, 'ACTIVE'),
('Henry Ford', 'henry.ford@example.com', 50, false, 'RETIRED');

-- 插入邊界值測試用戶
INSERT INTO test_users (user_name, email_address, age_years, is_active, status) VALUES
('Edge Case User 1', '', 0, true, 'ACTIVE'),                    -- 空 email
('Edge Case User 2', NULL, 150, true, 'ACTIVE'),               -- NULL email, 高年齡
('Edge Case User 3', 'edge3@test.com', NULL, true, 'ACTIVE'),  -- NULL 年齡
('Edge Case User 4', 'edge4@test.com', -1, false, 'INVALID'),  -- 負年齡
('', 'empty.name@test.com', 25, true, 'ACTIVE'),               -- 空用戶名
('Unicode 測試用戶', 'unicode@測試.com', 30, true, 'ACTIVE'),      -- Unicode 字符
('Very Long Name That Exceeds Normal Length Limits For Testing Purposes', 'long@test.com', 25, true, 'ACTIVE');

-- 插入大量隨機測試數據（用於效能測試）
INSERT INTO test_users (user_name, email_address, age_years, is_active, status)
SELECT
    'TestUser' || generate_series,
    'testuser' || generate_series || '@example.com',
    18 + (generate_series % 50),  -- 年齡 18-67
    CASE WHEN generate_series % 3 = 0 THEN false ELSE true END,  -- 約1/3不活躍
    CASE
        WHEN generate_series % 10 = 0 THEN 'SUSPENDED'
        WHEN generate_series % 15 = 0 THEN 'INACTIVE'
        WHEN generate_series % 20 = 0 THEN 'RETIRED'
        ELSE 'ACTIVE'
    END
FROM generate_series(1, 200);

-- 插入特殊字符測試數據
INSERT INTO test_users (user_name, email_address, age_years, is_active, status) VALUES
('O''Connor', 'oconnor@test.com', 35, true, 'ACTIVE'),         -- 單引號
('Smith & Jones', 'smith.jones@test.com', 40, true, 'ACTIVE'), -- 特殊字符
('José García', 'jose@test.com', 29, true, 'ACTIVE'),          -- 重音符號
('李小明', 'li@test.com', 26, true, 'ACTIVE'),                   -- 中文名
('Müller', 'muller@test.com', 33, true, 'ACTIVE'),             -- 德語字符
('Ñoño', 'nono@test.com', 28, true, 'ACTIVE');                 -- 西班牙語字符

-- 插入 SQL 注入測試數據（安全測試）
INSERT INTO test_users (user_name, email_address, age_years, is_active, status) VALUES
('Robert'; DROP TABLE users;--', 'sqli1@test.com', 25, true, 'ACTIVE'),
('1'' OR ''1''=''1', 'sqli2@test.com', 30, true, 'ACTIVE'),
('admin''/*', 'sqli3@test.com', 35, true, 'ACTIVE'),
('user"; DELETE FROM users WHERE "1"="1', 'sqli4@test.com', 28, true, 'ACTIVE');

-- 創建測試用的附加表（用於 JOIN 測試）
CREATE TABLE IF NOT EXISTS user_profiles (
    profile_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES test_users(user_id),
    bio TEXT,
    avatar_url VARCHAR(500),
    social_media JSONB,
    preferences JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 插入用戶資料
INSERT INTO user_profiles (user_id, bio, avatar_url, social_media, preferences)
SELECT
    user_id,
    'Biography for user ' || user_name,
    'https://example.com/avatar/' || user_id || '.jpg',
    '{"twitter": "@user' || user_id || '", "linkedin": "user' || user_id || '"}',
    '{"theme": "dark", "language": "en", "notifications": true}'
FROM test_users
WHERE user_id <= 50;  -- 只為前50個用戶創建資料

-- 創建測試用的標籤表
CREATE TABLE IF NOT EXISTS user_tags (
    tag_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES test_users(user_id),
    tag_name VARCHAR(50),
    tag_value VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 插入用戶標籤
INSERT INTO user_tags (user_id, tag_name, tag_value)
SELECT
    user_id,
    CASE (random() * 5)::int
        WHEN 0 THEN 'department'
        WHEN 1 THEN 'skill'
        WHEN 2 THEN 'location'
        WHEN 3 THEN 'level'
        ELSE 'category'
    END,
    CASE (random() * 10)::int
        WHEN 0 THEN 'IT'
        WHEN 1 THEN 'Marketing'
        WHEN 2 THEN 'Sales'
        WHEN 3 THEN 'HR'
        WHEN 4 THEN 'Finance'
        WHEN 5 THEN 'Junior'
        WHEN 6 THEN 'Senior'
        WHEN 7 THEN 'Manager'
        WHEN 8 THEN 'Director'
        ELSE 'Specialist'
    END
FROM test_users, generate_series(1, 3)  -- 每個用戶3個標籤
WHERE test_users.user_id <= 100;

-- 創建測試用的活動日誌表
CREATE TABLE IF NOT EXISTS user_activity_log (
    log_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES test_users(user_id),
    activity_type VARCHAR(50),
    activity_data JSONB,
    ip_address INET,
    user_agent TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 插入活動日誌（最近30天的活動）
INSERT INTO user_activity_log (user_id, activity_type, activity_data, ip_address, user_agent)
SELECT
    (random() * 100 + 1)::int,  -- 隨機用戶ID
    CASE (random() * 4)::int
        WHEN 0 THEN 'login'
        WHEN 1 THEN 'logout'
        WHEN 2 THEN 'profile_update'
        ELSE 'data_access'
    END,
    '{"timestamp": "' || (CURRENT_TIMESTAMP - (random() * 30)::int * INTERVAL '1 day') || '"}',
    ('192.168.' || (random() * 255)::int || '.' || (random() * 255)::int)::inet,
    'Mozilla/5.0 (Test Browser) FluentSQL/1.0'
FROM generate_series(1, 1000);  -- 1000條活動記錄

-- 創建測試統計視圖
CREATE OR REPLACE VIEW user_statistics AS
SELECT
    DATE(created_at) as date,
    COUNT(*) as new_users,
    COUNT(CASE WHEN is_active THEN 1 END) as active_users,
    AVG(age_years) as avg_age
FROM test_users
GROUP BY DATE(created_at)
ORDER BY date;

-- 創建索引以提升測試效能
CREATE INDEX IF NOT EXISTS idx_test_users_age ON test_users(age_years);
CREATE INDEX IF NOT EXISTS idx_test_users_status ON test_users(status);
CREATE INDEX IF NOT EXISTS idx_test_users_active ON test_users(is_active);
CREATE INDEX IF NOT EXISTS idx_test_users_email ON test_users(email_address);
CREATE INDEX IF NOT EXISTS idx_test_users_created ON test_users(created_at);
CREATE INDEX IF NOT EXISTS idx_test_users_name_gin ON test_users USING gin(to_tsvector('english', user_name));

-- 創建複合索引
CREATE INDEX IF NOT EXISTS idx_test_users_age_active ON test_users(age_years, is_active);
CREATE INDEX IF NOT EXISTS idx_test_users_status_created ON test_users(status, created_at);

-- 更新統計信息
ANALYZE test_users;
ANALYZE user_profiles;
ANALYZE user_tags;
ANALYZE user_activity_log;

-- 驗證數據插入
DO $$
DECLARE
    user_count INTEGER;
    profile_count INTEGER;
    tag_count INTEGER;
    log_count INTEGER;
BEGIN
    SELECT COUNT(*) INTO user_count FROM test_users;
    SELECT COUNT(*) INTO profile_count FROM user_profiles;
    SELECT COUNT(*) INTO tag_count FROM user_tags;
    SELECT COUNT(*) INTO log_count FROM user_activity_log;

    RAISE NOTICE '測試資料載入完成:';
    RAISE NOTICE '  用戶數量: %', user_count;
    RAISE NOTICE '  用戶資料數量: %', profile_count;
    RAISE NOTICE '  用戶標籤數量: %', tag_count;
    RAISE NOTICE '  活動日誌數量: %', log_count;

    -- 驗證是否有足夠的測試數據
    IF user_count < 200 THEN
        RAISE EXCEPTION '測試數據不足，期望至少200個用戶，實際: %', user_count;
    END IF;
END $$;
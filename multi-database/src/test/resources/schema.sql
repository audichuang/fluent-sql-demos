-- 測試資料庫結構初始化
-- 支援 H2、PostgreSQL、MySQL 語法

CREATE TABLE IF NOT EXISTS test_users (
    user_id BIGINT PRIMARY KEY,
    user_name VARCHAR(100) NOT NULL,
    email_address VARCHAR(200),
    age_years INTEGER,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- 插入測試資料
INSERT INTO test_users (user_id, user_name, email_address, age_years, is_active, created_at, updated_at) VALUES
(1, 'John Doe', 'john@example.com', 25, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Jane Smith', 'jane@example.com', 30, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Bob Johnson', 'bob@example.com', 35, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Alice Brown', 'alice@example.com', 28, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'Charlie Wilson', 'charlie@example.com', 40, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'Empty Name User', '', 22, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 'Null Email User', NULL, 33, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 建立測試用的產品表（用於測試 JOIN 查詢）
CREATE TABLE IF NOT EXISTS test_products (
    product_id BIGINT PRIMARY KEY,
    product_name VARCHAR(200) NOT NULL,
    price DECIMAL(10,2),
    category VARCHAR(100),
    created_by BIGINT,
    FOREIGN KEY (created_by) REFERENCES test_users(user_id)
);

INSERT INTO test_products (product_id, product_name, price, category, created_by) VALUES
(1, 'Laptop', 999.99, 'Electronics', 1),
(2, 'Mouse', 29.99, 'Electronics', 1),
(3, 'Keyboard', 79.99, 'Electronics', 2),
(4, 'Book', 19.99, 'Books', 2),
(5, 'Pen', 2.99, 'Stationery', 3);
-- ============================================
-- FluentSQL Multi-Database Demo - Schema Setup
-- ============================================
-- This file contains table schemas for all 4 databases
-- Execute the appropriate section for each database

-- ============================================
-- PostgreSQL Schema
-- ============================================
-- Database: fluent_sql_test
-- Host: 192.168.31.105:5444
-- User: postgres

-- Drop existing table (optional)
-- DROP TABLE IF EXISTS users CASCADE;

CREATE TABLE users (
    user_id BIGSERIAL PRIMARY KEY,
    user_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    age INTEGER,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create index for better query performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_created_at ON users(created_at);

-- Insert sample data
INSERT INTO users (user_id, user_name, email, age, is_active, created_at, updated_at) VALUES
(1, 'John Doe', 'john.doe@example.com', 30, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Jane Smith', 'jane.smith@example.com', 25, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Bob Johnson', 'bob.johnson@example.com', 35, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Verify
SELECT * FROM users;


-- ============================================
-- MySQL Schema
-- ============================================
-- Database: test_db
-- Host: localhost:3307
-- User: root

-- Drop existing table (optional)
-- DROP TABLE IF EXISTS accounts;

CREATE TABLE accounts (
    account_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    balance DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    account_type VARCHAR(50) NOT NULL,
    user_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create index for better query performance
CREATE INDEX idx_accounts_user_id ON accounts(user_id);
CREATE INDEX idx_accounts_account_type ON accounts(account_type);

-- Insert sample data
INSERT INTO accounts (account_id, balance, account_type, user_id, created_at, updated_at) VALUES
(1, 1000.00, 'SAVINGS', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 2500.50, 'CHECKING', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 5000.00, 'SAVINGS', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Verify
SELECT * FROM accounts;


-- ============================================
-- SQL Server Schema
-- ============================================
-- Database: test_db
-- Host: 192.168.31.247:1433
-- User: sa

-- Drop existing table (optional)
-- DROP TABLE IF EXISTS transactions;

CREATE TABLE transactions (
    transaction_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    created_at DATETIME DEFAULT GETDATE()
);

-- Create index for better query performance
CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_account_id ON transactions(account_id);
CREATE INDEX idx_transactions_created_at ON transactions(created_at);

-- Insert sample data
INSERT INTO transactions (user_id, account_id, amount, transaction_type, created_at) VALUES
(1, 1, 500.00, 'DEPOSIT', GETDATE()),
(1, 1, -200.00, 'WITHDRAWAL', GETDATE()),
(2, 3, 1000.00, 'DEPOSIT', GETDATE());

-- Verify
SELECT * FROM transactions;


-- ============================================
-- Oracle Schema
-- ============================================
-- Database: XEPDB1
-- Host: 192.168.31.247:1521
-- User: system

-- Drop existing table (optional)
-- DROP TABLE audit_log;

CREATE TABLE audit_log (
    log_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    operation VARCHAR2(100) NOT NULL,
    details VARCHAR2(500),
    user_id NUMBER,
    account_id NUMBER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create index for better query performance
CREATE INDEX idx_audit_log_operation ON audit_log(operation);
CREATE INDEX idx_audit_log_user_id ON audit_log(user_id);
CREATE INDEX idx_audit_log_created_at ON audit_log(created_at);

-- Insert sample data
INSERT INTO audit_log (operation, details, user_id, account_id, created_at) VALUES
('USER_LOGIN', 'User logged in successfully', 1, NULL, CURRENT_TIMESTAMP);

INSERT INTO audit_log (operation, details, user_id, account_id, created_at) VALUES
('ACCOUNT_CREATE', 'New account created', 1, 1, CURRENT_TIMESTAMP);

INSERT INTO audit_log (operation, details, user_id, account_id, created_at) VALUES
('TRANSACTION_PROCESS', 'Transaction processed successfully', 1, 1, CURRENT_TIMESTAMP);

-- Commit Oracle transaction
COMMIT;

-- Verify
SELECT * FROM audit_log;


-- ============================================
-- Verification Queries
-- ============================================

-- PostgreSQL
-- SELECT COUNT(*) as user_count FROM users;

-- MySQL
-- SELECT COUNT(*) as account_count FROM accounts;

-- SQL Server
-- SELECT COUNT(*) as transaction_count FROM transactions;

-- Oracle
-- SELECT COUNT(*) as audit_log_count FROM audit_log;


-- ============================================
-- Cleanup (Optional - Use with caution!)
-- ============================================

-- PostgreSQL
-- DROP TABLE IF EXISTS users CASCADE;

-- MySQL
-- DROP TABLE IF EXISTS accounts;

-- SQL Server
-- DROP TABLE IF EXISTS transactions;

-- Oracle
-- DROP TABLE audit_log;

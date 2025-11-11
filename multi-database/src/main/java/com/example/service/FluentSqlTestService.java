package com.example.service;

import com.example.entity.User;
import com.example.entity.Product;
import io.github.audichuang.fluentsql.FluentSql;
import io.github.audichuang.fluentsql.enums.DB;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * FluentSQL 測試服務
 * 展示各種 FluentSQL 功能的使用方式
 */
@Slf4j
@Service
public class FluentSqlTestService {

    @Autowired
    private FluentSql fluentSql;

    /**
     * 測試基本 SQL 檔案查詢 - 返回實體列表
     */
    public List<User> findActiveUsers() {
        log.info("=== 測試：SQL 檔案查詢活躍用戶 ===");

        return fluentSql
                .from(DB.MYSQL)
                .sqlFile("mysql/findAllUsers")
                .param("isActive", true)
                .debug()
                .as(User.class)
                .getList();
    }

    /**
     * 測試帶動態條件的查詢
     */
    public List<User> findUsersByConditions(Boolean isActive, Integer minAge, Integer maxAge, String usernamePattern) {
        log.info("=== 測試：動態條件查詢用戶 ===");

        Map<String, Object> params = new HashMap<>();
        if (isActive != null) {
            params.put("isActive", isActive);
        }
        if (minAge != null) {
            params.put("minAge", minAge);
        }
        if (maxAge != null) {
            params.put("maxAge", maxAge);
        }
        if (usernamePattern != null) {
            params.put("usernameLike", "%" + usernamePattern + "%");
        }

        return fluentSql
                .from("mysql")
                .sqlFile("mysql/findAllUsers")
                .paramMap(params)
                .debug()
                .as(User.class)
                .getList();
    }

    /**
     * 測試單筆查詢
     */
    public Optional<User> findUserById(Long userId) {
        log.info("=== 測試：查詢單個用戶 ===");

        return fluentSql
                .from(DB.MYSQL)
                .sqlFile("mysql/findUserById")
                .param("userId", userId)
                .showSql(true)
                .as(User.class)
                .getOne();
    }

    /**
     * 測試原生 SQL 查詢
     */
    public List<Map<String, Object>> findUsersWithNativeSQL(Integer minAge) {
        log.info("=== 測試：原生 SQL 查詢 ===");

        String sql = """
            SELECT id, username, email, age, balance, created_at
            FROM users
            WHERE 1=1
            [AND age >= :minAge]
            [AND is_active = :isActive]
            ORDER BY created_at DESC
            """;

        Map<String, Object> params = new HashMap<>();
        if (minAge != null) {
            params.put("minAge", minAge);
        }
        params.put("isActive", true);

        return fluentSql
                .from("mysql")
                .nativeSql(sql)
                .paramMap(params)
                .debug()
                .getList();
    }

    /**
     * 測試商品查詢（在 SQL Server 上）
     */
    public List<Product> findProductsByCategory(String category, BigDecimal minPrice, BigDecimal maxPrice) {
        log.info("=== 測試：SQL Server 商品查詢 ===");

        Map<String, Object> params = new HashMap<>();
        params.put("isAvailable", true);
        if (category != null) {
            params.put("category", category);
        }
        if (minPrice != null) {
            params.put("minPrice", minPrice);
        }
        if (maxPrice != null) {
            params.put("maxPrice", maxPrice);
        }

        return fluentSql
                .from(DB.MSSQL)
                .sqlFile("mssql/findProducts")
                .paramMap(params)
                .debug()
                .as(Product.class)
                .getList();
    }

    /**
     * 測試複雜 JOIN 查詢
     */
    public List<Map<String, Object>> findOrdersWithDetails(String status, Long userId,
                                                           LocalDateTime startDate, LocalDateTime endDate) {
        log.info("=== 測試：複雜 JOIN 查詢訂單詳情 ===");

        Map<String, Object> params = new HashMap<>();
        if (status != null) {
            params.put("status", status);
        }
        if (userId != null) {
            params.put("userId", userId);
        }
        if (startDate != null) {
            params.put("startDate", startDate);
        }
        if (endDate != null) {
            params.put("endDate", endDate);
        }

        return fluentSql
                .from("mysql")
                .sqlFile("mysql/findOrdersWithDetails")
                .paramMap(params)
                .orderBy("order_date DESC", "id DESC")
                .debug()
                .getList();
    }

    /**
     * 測試統計查詢
     */
    public Optional<Map<String, Object>> getOrderStatistics(String status, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("=== 測試：統計查詢 ===");

        Map<String, Object> params = new HashMap<>();
        if (status != null) {
            params.put("status", status);
        }
        if (startDate != null) {
            params.put("startDate", startDate);
        }
        if (endDate != null) {
            params.put("endDate", endDate);
        }

        return fluentSql
                .from(DB.MYSQL)
                .sqlFile("mysql/getOrderStatistics")
                .paramMap(params)
                .debug()
                .getOne();
    }

    /**
     * 測試計數查詢
     */
    public long countActiveUsers() {
        log.info("=== 測試：計數查詢 ===");

        return fluentSql
                .from("mysql")
                .sqlFile("mysql/findAllUsers")
                .param("isActive", true)
                .debug()
                .count();
    }

    /**
     * 測試存在性查詢
     */
    public boolean userExists(String username) {
        log.info("=== 測試：存在性查詢 ===");

        return fluentSql
                .from(DB.MYSQL)
                .nativeSql("SELECT 1 FROM users WHERE username = :username")
                .param("username", username)
                .debug()
                .exists();
    }

    /**
     * 測試更新操作
     */
    @Transactional("transactionManagerMysql")
    public int updateUserBalance(Long userId, BigDecimal newBalance) {
        log.info("=== 測試：更新操作 ===");

        return fluentSql
                .from("mysql")
                .nativeSql("UPDATE users SET balance = :balance, updated_at = :updatedAt WHERE id = :userId")
                .param("userId", userId)
                .param("balance", newBalance)
                .param("updatedAt", LocalDateTime.now())
                .debug()
                .update();
    }

    /**
     * 測試插入操作
     */
    @Transactional("transactionManagerMysql")
    public int insertUser(String username, String email, String fullName, Integer age) {
        log.info("=== 測試：插入操作 ===");

        return fluentSql
                .from(DB.MYSQL)
                .nativeSql("""
                    INSERT INTO users (username, email, full_name, age, is_active, balance, created_at)
                    VALUES (:username, :email, :fullName, :age, :isActive, :balance, :createdAt)
                    """)
                .param("username", username)
                .param("email", email)
                .param("fullName", fullName)
                .param("age", age)
                .param("isActive", true)
                .param("balance", BigDecimal.ZERO)
                .param("createdAt", LocalDateTime.now())
                .debug()
                .insert();
    }

    /**
     * 測試跨資料庫操作（僅展示，實際需要數據同步機制）
     */
    public void demonstrateCrossDatabaseOperations() {
        log.info("=== 測試：跨資料庫操作展示 ===");

        // 從 MySQL 查詢用戶
        List<User> users = fluentSql
                .from("mysql")
                .nativeSql("SELECT * FROM users WHERE is_active = :active LIMIT 5")
                .param("active", true)
                .debug()
                .as(User.class)
                .getList();

        log.info("從 MySQL 查詢到 {} 個用戶", users.size());

        // 從 SQL Server 查詢商品
        List<Product> products = fluentSql
                .from("mssql")
                .nativeSql("SELECT TOP 5 * FROM products WHERE is_available = :available")
                .param("available", true)
                .debug()
                .as(Product.class)
                .getList();

        log.info("從 SQL Server 查詢到 {} 個商品", products.size());
    }

    /**
     * 測試 trim 功能
     */
    public List<User> findUsersWithTrim() {
        log.info("=== 測試：Trim 功能 ===");

        return fluentSql
                .from("mysql")
                .nativeSql("SELECT id, username, email, full_name FROM users LIMIT 5")
                .trim(true)
                .debug()
                .as(User.class)
                .getList();
    }

    // ================== PostgreSQL 專用方法 ==================

    /**
     * 測試 PostgreSQL 基本查詢 - 從 PostgreSQL 查詢用戶
     */
    public List<User> findActiveUsersFromPostgreSQL() {
        log.info("=== 測試：PostgreSQL 查詢活躍用戶 ===");

        return fluentSql
                .from("postgresql")
                .sqlFile("postgresql/findAllUsers")
                .param("isActive", true)
                .debug()
                .as(User.class)
                .getList();
    }

    /**
     * 測試 PostgreSQL 原生 SQL 查詢
     */
    public List<Map<String, Object>> findUsersFromPostgreSQLWithNativeSQL(Integer minAge) {
        log.info("=== 測試：PostgreSQL 原生 SQL 查詢 ===");

        String sql = """
            SELECT id, username, email, age, balance, created_at
            FROM users
            WHERE 1=1
            [AND age >= :minAge]
            [AND is_active = :isActive]
            ORDER BY created_at DESC
            LIMIT 10
            """;

        Map<String, Object> params = new HashMap<>();
        if (minAge != null) {
            params.put("minAge", minAge);
        }
        params.put("isActive", true);

        return fluentSql
                .from("postgresql")
                .nativeSql(sql)
                .paramMap(params)
                .debug()
                .getList();
    }

    /**
     * 測試 PostgreSQL 商品查詢
     */
    public List<Product> findProductsFromPostgreSQL(String category, BigDecimal minPrice, BigDecimal maxPrice) {
        log.info("=== 測試：PostgreSQL 商品查詢 ===");

        Map<String, Object> params = new HashMap<>();
        params.put("isAvailable", true);
        if (category != null) {
            params.put("category", category);
        }
        if (minPrice != null) {
            params.put("minPrice", minPrice);
        }
        if (maxPrice != null) {
            params.put("maxPrice", maxPrice);
        }

        return fluentSql
                .from("postgresql")
                .sqlFile("postgresql/findProducts")
                .paramMap(params)
                .debug()
                .as(Product.class)
                .getList();
    }

    /**
     * 測試 PostgreSQL 單筆查詢
     */
    public Optional<User> findUserByIdFromPostgreSQL(Long userId) {
        log.info("=== 測試：PostgreSQL 查詢單個用戶 ===");

        return fluentSql
                .from("postgresql")
                .sqlFile("postgresql/findUserById")
                .param("userId", userId)
                .showSql(true)
                .as(User.class)
                .getOne();
    }

    /**
     * 測試 PostgreSQL 計數查詢
     */
    public long countActiveUsersFromPostgreSQL() {
        log.info("=== 測試：PostgreSQL 計數查詢 ===");

        return fluentSql
                .from("postgresql")
                .sqlFile("postgresql/findAllUsers")
                .param("isActive", true)
                .debug()
                .count();
    }

    /**
     * 測試 PostgreSQL 更新操作
     */
    @Transactional("transactionManagerPostgresql")
    public int updateUserBalanceInPostgreSQL(Long userId, BigDecimal newBalance) {
        log.info("=== 測試：PostgreSQL 更新操作 ===");

        return fluentSql
                .from("postgresql")
                .nativeSql("UPDATE users SET balance = :balance, updated_at = CURRENT_TIMESTAMP WHERE id = :userId")
                .param("userId", userId)
                .param("balance", newBalance)
                .debug()
                .update();
    }

    /**
     * 測試 PostgreSQL 插入操作
     */
    @Transactional("transactionManagerPostgresql")
    public int insertUserIntoPostgreSQL(String username, String email, String fullName, Integer age) {
        log.info("=== 測試：PostgreSQL 插入操作 ===");

        return fluentSql
                .from("postgresql")
                .nativeSql("""
                    INSERT INTO users (username, email, full_name, age, is_active, balance, created_at)
                    VALUES (:username, :email, :fullName, :age, :isActive, :balance, CURRENT_TIMESTAMP)
                    """)
                .param("username", username)
                .param("email", email)
                .param("fullName", fullName)
                .param("age", age)
                .param("isActive", true)
                .param("balance", BigDecimal.ZERO)
                .debug()
                .insert();
    }

    /**
     * 測試跨資料庫對比 - MySQL vs PostgreSQL
     */
    public Map<String, Object> compareMySQLAndPostgreSQL() {
        log.info("=== 測試：MySQL vs PostgreSQL 跨資料庫對比 ===");

        Map<String, Object> result = new HashMap<>();

        // 從 MySQL 查詢用戶數據
        List<User> mysqlUsers = fluentSql
                .from("mysql")
                .nativeSql("SELECT * FROM users WHERE is_active = :active ORDER BY created_at DESC LIMIT 5")
                .param("active", true)
                .debug()
                .as(User.class)
                .getList();

        // 從 PostgreSQL 查詢用戶數據
        List<User> postgresqlUsers = fluentSql
                .from("postgresql")
                .nativeSql("SELECT * FROM users WHERE is_active = :active ORDER BY created_at DESC LIMIT 5")
                .param("active", true)
                .debug()
                .as(User.class)
                .getList();

        // 統計對比
        long mysqlCount = fluentSql
                .from("mysql")
                .nativeSql("SELECT COUNT(*) FROM users WHERE is_active = :active")
                .param("active", true)
                .debug()
                .count();

        long postgresqlCount = fluentSql
                .from("postgresql")
                .nativeSql("SELECT COUNT(*) FROM users WHERE is_active = :active")
                .param("active", true)
                .debug()
                .count();

        result.put("mysql_users", mysqlUsers);
        result.put("postgresql_users", postgresqlUsers);
        result.put("mysql_active_user_count", mysqlCount);
        result.put("postgresql_active_user_count", postgresqlCount);

        log.info("MySQL 活躍用戶數: {}, PostgreSQL 活躍用戶數: {}", mysqlCount, postgresqlCount);

        return result;
    }

    /**
     * 測試 PostgreSQL 特有功能 - 使用 PostgreSQL 語法
     */
    public List<Map<String, Object>> testPostgreSQLSpecificFeatures() {
        log.info("=== 測試：PostgreSQL 特有功能 ===");

        // 使用 PostgreSQL 的 JSON 聚合功能和窗口函數
        String sql = """
            SELECT
                u.id,
                u.username,
                u.email,
                u.age,
                u.balance,
                COUNT(o.id) as order_count,
                ROW_NUMBER() OVER (ORDER BY u.balance DESC) as balance_rank,
                CASE
                    WHEN u.age < 30 THEN 'Young'
                    WHEN u.age < 50 THEN 'Middle'
                    ELSE 'Senior'
                END as age_group
            FROM users u
            LEFT JOIN orders o ON u.id = o.user_id
            WHERE u.is_active = :isActive
            GROUP BY u.id, u.username, u.email, u.age, u.balance
            ORDER BY u.balance DESC
            LIMIT 10
            """;

        return fluentSql
                .from("postgresql")
                .nativeSql(sql)
                .param("isActive", true)
                .debug()
                .getList();
    }

    // ================== SQL Server 專用方法 ==================

    /**
     * 測試 SQL Server 基本查詢 - 從 SQL Server 查詢用戶
     */
    public List<User> findActiveUsersFromSQLServer() {
        log.info("=== 測試：SQL Server 查詢活躍用戶 ===");

        return fluentSql
                .from("mssql")
                .sqlFile("mssql/findAllUsers")
                .param("isActive", true)
                .debug()
                .as(User.class)
                .getList();
    }

    /**
     * 測試 SQL Server 原生 SQL 查詢
     */
    public List<Map<String, Object>> findUsersFromSQLServerWithNativeSQL(Integer minAge) {
        log.info("=== 測試：SQL Server 原生 SQL 查詢 ===");

        String sql = """
            SELECT id, username, email, age, balance, created_at
            FROM users
            WHERE 1=1
            [AND age >= :minAge]
            [AND is_active = :isActive]
            ORDER BY created_at DESC
            """;

        Map<String, Object> params = new HashMap<>();
        if (minAge != null) {
            params.put("minAge", minAge);
        }
        params.put("isActive", true);

        return fluentSql
                .from("mssql")
                .nativeSql(sql)
                .paramMap(params)
                .debug()
                .getList();
    }

    /**
     * 測試 SQL Server 商品查詢
     */
    public List<Product> findProductsFromSQLServer(String category, BigDecimal minPrice, BigDecimal maxPrice) {
        log.info("=== 測試：SQL Server 商品查詢 ===");

        Map<String, Object> params = new HashMap<>();
        params.put("isAvailable", true);
        if (category != null) {
            params.put("category", category);
        }
        if (minPrice != null) {
            params.put("minPrice", minPrice);
        }
        if (maxPrice != null) {
            params.put("maxPrice", maxPrice);
        }

        return fluentSql
                .from("mssql")
                .sqlFile("mssql/findProducts")
                .paramMap(params)
                .debug()
                .as(Product.class)
                .getList();
    }

    /**
     * 測試 SQL Server 單筆查詢
     */
    public Optional<User> findUserByIdFromSQLServer(Long userId) {
        log.info("=== 測試：SQL Server 查詢單個用戶 ===");

        return fluentSql
                .from("mssql")
                .sqlFile("mssql/findUserById")
                .param("userId", userId)
                .showSql(true)
                .as(User.class)
                .getOne();
    }

    /**
     * 測試 SQL Server 計數查詢
     */
    public long countActiveUsersFromSQLServer() {
        log.info("=== 測試：SQL Server 計數查詢 ===");

        return fluentSql
                .from("mssql")
                .sqlFile("mssql/findAllUsers")
                .param("isActive", true)
                .debug()
                .count();
    }

    /**
     * 測試 SQL Server 更新操作
     */
    @Transactional("transactionManagerMssql")
    public int updateUserBalanceInSQLServer(Long userId, BigDecimal newBalance) {
        log.info("=== 測試：SQL Server 更新操作 ===");

        return fluentSql
                .from("mssql")
                .nativeSql("UPDATE users SET balance = :balance, updated_at = GETDATE() WHERE id = :userId")
                .param("userId", userId)
                .param("balance", newBalance)
                .debug()
                .update();
    }

    /**
     * 測試 SQL Server 插入操作
     */
    @Transactional("transactionManagerMssql")
    public int insertUserIntoSQLServer(String username, String email, String fullName, Integer age) {
        log.info("=== 測試：SQL Server 插入操作 ===");

        return fluentSql
                .from("mssql")
                .nativeSql("""
                    INSERT INTO users (username, email, full_name, age, is_active, balance, created_at)
                    VALUES (:username, :email, :fullName, :age, :isActive, :balance, GETDATE())
                    """)
                .param("username", username)
                .param("email", email)
                .param("fullName", fullName)
                .param("age", age)
                .param("isActive", true)
                .param("balance", BigDecimal.ZERO)
                .debug()
                .insert();
    }

    /**
     * 測試 SQL Server 特有功能 - 使用 SQL Server 語法
     */
    public List<Map<String, Object>> testSQLServerSpecificFeatures() {
        log.info("=== 測試：SQL Server 特有功能 ===");

        // 使用 SQL Server 的窗口函數和 CTE
        String sql = """
            WITH UserOrderStats AS (
                SELECT
                    u.id,
                    u.username,
                    u.email,
                    u.age,
                    u.balance,
                    COUNT(o.id) as order_count,
                    ROW_NUMBER() OVER (ORDER BY u.balance DESC) as balance_rank,
                    CASE
                        WHEN u.age < 30 THEN 'Young'
                        WHEN u.age < 50 THEN 'Middle'
                        ELSE 'Senior'
                    END as age_group
                FROM users u
                LEFT JOIN orders o ON u.id = o.user_id
                WHERE u.is_active = :isActive
                GROUP BY u.id, u.username, u.email, u.age, u.balance
            )
            SELECT TOP 10 *
            FROM UserOrderStats
            ORDER BY balance DESC
            """;

        return fluentSql
                .from("mssql")
                .nativeSql(sql)
                .param("isActive", true)
                .debug()
                .getList();
    }

    /**
     * 測試三資料庫對比 - MySQL vs PostgreSQL vs SQL Server
     */
    public Map<String, Object> compareAllThreeDatabases() {
        log.info("=== 測試：三資料庫全面對比 ===");

        Map<String, Object> result = new HashMap<>();

        // 從 MySQL 查詢用戶數據
        List<User> mysqlUsers = fluentSql
                .from("mysql")
                .nativeSql("SELECT * FROM users WHERE is_active = :active ORDER BY created_at DESC LIMIT 3")
                .param("active", true)
                .debug()
                .as(User.class)
                .getList();

        // 從 PostgreSQL 查詢用戶數據
        List<User> postgresqlUsers = fluentSql
                .from("postgresql")
                .nativeSql("SELECT * FROM users WHERE is_active = :active ORDER BY created_at DESC LIMIT 3")
                .param("active", true)
                .debug()
                .as(User.class)
                .getList();

        // 從 SQL Server 查詢用戶數據
        List<User> sqlServerUsers = fluentSql
                .from("mssql")
                .nativeSql("SELECT TOP 3 * FROM users WHERE is_active = :active ORDER BY created_at DESC")
                .param("active", true)
                .debug()
                .as(User.class)
                .getList();

        // 統計對比
        long mysqlCount = fluentSql
                .from("mysql")
                .nativeSql("SELECT COUNT(*) FROM users WHERE is_active = :active")
                .param("active", true)
                .debug()
                .count();

        long postgresqlCount = fluentSql
                .from("postgresql")
                .nativeSql("SELECT COUNT(*) FROM users WHERE is_active = :active")
                .param("active", true)
                .debug()
                .count();

        long sqlServerCount = fluentSql
                .from("mssql")
                .nativeSql("SELECT COUNT(*) FROM users WHERE is_active = :active")
                .param("active", true)
                .debug()
                .count();

        result.put("mysql_users", mysqlUsers);
        result.put("postgresql_users", postgresqlUsers);
        result.put("sqlserver_users", sqlServerUsers);
        result.put("mysql_active_user_count", mysqlCount);
        result.put("postgresql_active_user_count", postgresqlCount);
        result.put("sqlserver_active_user_count", sqlServerCount);

        log.info("MySQL 活躍用戶數: {}, PostgreSQL 活躍用戶數: {}, SQL Server 活躍用戶數: {}",
                mysqlCount, postgresqlCount, sqlServerCount);

        return result;
    }
}
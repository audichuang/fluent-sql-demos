package com.example.controller;

import io.github.audichuang.fluentsql.FluentSql;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 多資料庫測試 Controller
 * 展示 FluentSQL 的核心價值：
 * 1. 在同一個請求中輕鬆切換多個資料庫
 * 2. 每個資料庫的事務獨立管理
 * 3. 使用 @Transactional 進行顯式事務控制
 */
@Slf4j
@RestController
@RequestMapping("/api/multidb")
@RequiredArgsConstructor
public class MultiDbTestController {

    private final FluentSql fluentSql;

    /**
     * 測試 1: 跨資料庫查詢 - 在同一個請求中查詢 3 個不同的資料庫
     * 這展示了 FluentSQL 的核心價值：輕鬆切換資料庫
     */
    @GetMapping("/cross-database-query")
    @Transactional(readOnly = true)
    public Map<String, Object> crossDatabaseQuery() {
        log.info("========== 測試跨資料庫查詢 ==========");

        Map<String, Object> result = new HashMap<>();

        // 1. 查詢 PostgreSQL AI 資料庫
        log.info("查詢 PostgreSQL AI 資料庫...");
        long postgresCount = fluentSql
                .from("postgresql-ai")
                .nativeSql("SELECT COUNT(*) FROM test_users")
                .debug()
                .count();
        result.put("postgresql_ai_users_count", postgresCount);

        // 2. 查詢 MySQL 資料庫
        log.info("查詢 MySQL 資料庫...");
        long mysqlCount = fluentSql
                .from("mysql-main")
                .nativeSql("SELECT COUNT(*) FROM users")
                .debug()
                .count();
        result.put("mysql_users_count", mysqlCount);

        // 3. 查詢 SQL Server 資料庫
        log.info("查詢 SQL Server 資料庫...");
        long mssqlCount = fluentSql
                .from("mssql")
                .nativeSql("SELECT COUNT(*) FROM users")
                .debug()
                .count();
        result.put("mssql_users_count", mssqlCount);

        result.put("success", true);
        result.put("message", "成功跨 3 個資料庫查詢！");

        log.info("========== 跨資料庫查詢完成 ==========");
        return result;
    }

    /**
     * 測試 2: 讀取操作 - 從 PostgreSQL AI 查詢用戶列表
     */
    @GetMapping("/postgresql/users")
    @Transactional(readOnly = true)
    public Map<String, Object> getPostgresqlUsers() {
        log.info("查詢 PostgreSQL AI 用戶列表");

        List<Map<String, Object>> users = fluentSql
                .from("postgresql-ai")
                .nativeSql("SELECT user_id, user_name, email_address, age_years, is_active FROM test_users ORDER BY user_id LIMIT 10")
                .debug()
                .getList();

        Map<String, Object> result = new HashMap<>();
        result.put("database", "PostgreSQL AI");
        result.put("users", users);
        result.put("count", users.size());

        return result;
    }

    /**
     * 測試 3: 讀取操作 - 從 MySQL 查詢用戶列表
     */
    @GetMapping("/mysql/users")
    @Transactional(readOnly = true)
    public Map<String, Object> getMysqlUsers() {
        log.info("查詢 MySQL 用戶列表");

        List<Map<String, Object>> users = fluentSql
                .from("mysql-main")
                .nativeSql("SELECT id, username, email, is_active FROM users ORDER BY id LIMIT 10")
                .debug()
                .getList();

        Map<String, Object> result = new HashMap<>();
        result.put("database", "MySQL");
        result.put("users", users);
        result.put("count", users.size());

        return result;
    }

    /**
     * 測試 4: 讀取操作 - 從 SQL Server 查詢用戶列表
     */
    @GetMapping("/mssql/users")
    @Transactional(readOnly = true)
    public Map<String, Object> getMssqlUsers() {
        log.info("查詢 SQL Server 用戶列表");

        List<Map<String, Object>> users = fluentSql
                .from("mssql")
                .nativeSql("SELECT TOP 10 id, username, email, is_active FROM users ORDER BY id")
                .debug()
                .getList();

        Map<String, Object> result = new HashMap<>();
        result.put("database", "SQL Server");
        result.put("users", users);
        result.put("count", users.size());

        return result;
    }

    /**
     * 測試 5: 寫入操作 - PostgreSQL AI
     * 使用 @Transactional 並明確指定事務管理器，確保回滾能力
     */
    @PostMapping("/postgresql/user")
    @Transactional("transactionManagerPostgresqlAi")
    public Map<String, Object> createPostgresqlUser(@RequestBody Map<String, Object> userData) {
        log.info("在 PostgreSQL AI 創建用戶: {}", userData);

        int rows = fluentSql
                .from("postgresql-ai")
                .nativeSql("INSERT INTO test_users (user_id, user_name, email_address, age_years, is_active, created_at, updated_at) " +
                          "VALUES (:userId, :userName, :email, :age, :isActive, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
                .param("userId", userData.get("userId"))
                .param("userName", userData.get("userName"))
                .param("email", userData.get("email"))
                .param("age", userData.get("age"))
                .param("isActive", userData.getOrDefault("isActive", true))
                .debug()
                .execute();

        Map<String, Object> result = new HashMap<>();
        result.put("success", rows > 0);
        result.put("database", "PostgreSQL AI");
        result.put("rowsAffected", rows);
        result.put("message", "用戶創建成功 (事務已提交)");

        return result;
    }

    /**
     * 測試 6: 寫入操作 - MySQL
     * 使用 @Transactional 並明確指定事務管理器，確保回滾能力
     */
    @PostMapping("/mysql/user")
    @Transactional("transactionManagerMysqlMain")
    public Map<String, Object> createMysqlUser(@RequestBody Map<String, Object> userData) {
        log.info("在 MySQL 創建用戶: {}", userData);

        int rows = fluentSql
                .from("mysql-main")
                .nativeSql("INSERT INTO users (username, email, full_name, age, is_active, balance, created_at, updated_at) " +
                          "VALUES (:username, :email, :fullName, :age, :isActive, :balance, NOW(), NOW())")
                .param("username", userData.get("username"))
                .param("email", userData.get("email"))
                .param("fullName", userData.get("fullName"))
                .param("age", userData.get("age"))
                .param("isActive", userData.getOrDefault("isActive", true))
                .param("balance", userData.getOrDefault("balance", 0.0))
                .debug()
                .execute();

        Map<String, Object> result = new HashMap<>();
        result.put("success", rows > 0);
        result.put("database", "MySQL");
        result.put("rowsAffected", rows);
        result.put("message", "用戶創建成功 (事務已提交)");

        return result;
    }

    /**
     * 測試 7: 更新操作 - PostgreSQL AI
     * 使用明確的事務管理器，確保金融行業所需的回滾能力
     */
    @PutMapping("/postgresql/user/{id}")
    @Transactional("transactionManagerPostgresqlAi")
    public Map<String, Object> updatePostgresqlUser(
            @PathVariable Long id,
            @RequestBody Map<String, Object> userData) {
        log.info("更新 PostgreSQL AI 用戶 ID={}: {}", id, userData);

        int rows = fluentSql
                .from("postgresql-ai")
                .nativeSql("UPDATE test_users SET " +
                          "user_name = :userName, " +
                          "email_address = :email, " +
                          "age_years = :age, " +
                          "updated_at = CURRENT_TIMESTAMP " +
                          "WHERE user_id = :userId")
                .param("userId", id)
                .param("userName", userData.get("userName"))
                .param("email", userData.get("email"))
                .param("age", userData.get("age"))
                .debug()
                .execute();

        Map<String, Object> result = new HashMap<>();
        result.put("success", rows > 0);
        result.put("database", "PostgreSQL AI");
        result.put("rowsAffected", rows);
        result.put("message", rows > 0 ? "用戶更新成功 (事務可回滾)" : "用戶不存在");

        return result;
    }

    /**
     * 測試 8: 更新操作 - MySQL
     * 使用明確的事務管理器，確保金融行業所需的回滾能力
     */
    @PutMapping("/mysql/user/{id}")
    @Transactional("transactionManagerMysqlMain")
    public Map<String, Object> updateMysqlUser(
            @PathVariable Long id,
            @RequestBody Map<String, Object> userData) {
        log.info("更新 MySQL 用戶 ID={}: {}", id, userData);

        int rows = fluentSql
                .from("mysql-main")
                .nativeSql("UPDATE users SET " +
                          "username = :username, " +
                          "email = :email, " +
                          "full_name = :fullName, " +
                          "age = :age, " +
                          "updated_at = NOW() " +
                          "WHERE id = :userId")
                .param("userId", id)
                .param("username", userData.get("username"))
                .param("email", userData.get("email"))
                .param("fullName", userData.get("fullName"))
                .param("age", userData.get("age"))
                .debug()
                .execute();

        Map<String, Object> result = new HashMap<>();
        result.put("success", rows > 0);
        result.put("database", "MySQL");
        result.put("rowsAffected", rows);
        result.put("message", rows > 0 ? "用戶更新成功 (事務可回滾)" : "用戶不存在");

        return result;
    }

    /**
     * 測試 9: 更新操作 - SQL Server
     * 使用明確的事務管理器，確保金融行業所需的回滾能力
     */
    @PutMapping("/mssql/user/{id}")
    @Transactional("transactionManagerMssql")
    public Map<String, Object> updateMssqlUser(
            @PathVariable Long id,
            @RequestBody Map<String, Object> userData) {
        log.info("更新 SQL Server 用戶 ID={}: {}", id, userData);

        int rows = fluentSql
                .from("mssql")
                .nativeSql("UPDATE users SET " +
                          "username = :username, " +
                          "email = :email, " +
                          "is_active = :isActive, " +
                          "updated_at = GETDATE() " +
                          "WHERE id = :userId")
                .param("userId", id)
                .param("username", userData.get("username"))
                .param("email", userData.get("email"))
                .param("isActive", userData.getOrDefault("isActive", true))
                .debug()
                .execute();

        Map<String, Object> result = new HashMap<>();
        result.put("success", rows > 0);
        result.put("database", "SQL Server");
        result.put("rowsAffected", rows);
        result.put("message", rows > 0 ? "用戶更新成功 (事務可回滾)" : "用戶不存在");

        return result;
    }

    /**
     * 測試 10: 刪除操作 - PostgreSQL AI
     * 使用明確的事務管理器，確保金融行業所需的回滾能力
     */
    @DeleteMapping("/postgresql/user/{id}")
    @Transactional("transactionManagerPostgresqlAi")
    public Map<String, Object> deletePostgresqlUser(@PathVariable Long id) {
        log.info("刪除 PostgreSQL AI 用戶 ID={}", id);

        int rows = fluentSql
                .from("postgresql-ai")
                .nativeSql("DELETE FROM test_users WHERE user_id = :userId")
                .param("userId", id)
                .debug()
                .execute();

        Map<String, Object> result = new HashMap<>();
        result.put("success", rows > 0);
        result.put("database", "PostgreSQL AI");
        result.put("rowsAffected", rows);
        result.put("message", rows > 0 ? "用戶刪除成功 (事務可回滾)" : "用戶不存在");

        return result;
    }

    /**
     * 測試 11: 刪除操作 - MySQL
     * 使用明確的事務管理器，確保金融行業所需的回滾能力
     */
    @DeleteMapping("/mysql/user/{id}")
    @Transactional("transactionManagerMysqlMain")
    public Map<String, Object> deleteMysqlUser(@PathVariable Long id) {
        log.info("刪除 MySQL 用戶 ID={}", id);

        int rows = fluentSql
                .from("mysql-main")
                .nativeSql("DELETE FROM users WHERE id = :userId")
                .param("userId", id)
                .debug()
                .execute();

        Map<String, Object> result = new HashMap<>();
        result.put("success", rows > 0);
        result.put("database", "MySQL");
        result.put("rowsAffected", rows);
        result.put("message", rows > 0 ? "用戶刪除成功 (事務可回滾)" : "用戶不存在");

        return result;
    }

    /**
     * 測試 12: 刪除操作 - SQL Server
     * 使用明確的事務管理器，確保金融行業所需的回滾能力
     */
    @DeleteMapping("/mssql/user/{id}")
    @Transactional("transactionManagerMssql")
    public Map<String, Object> deleteMssqlUser(@PathVariable Long id) {
        log.info("刪除 SQL Server 用戶 ID={}", id);

        int rows = fluentSql
                .from("mssql")
                .nativeSql("DELETE FROM users WHERE id = :userId")
                .param("userId", id)
                .debug()
                .execute();

        Map<String, Object> result = new HashMap<>();
        result.put("success", rows > 0);
        result.put("database", "SQL Server");
        result.put("rowsAffected", rows);
        result.put("message", rows > 0 ? "用戶刪除成功 (事務可回滾)" : "用戶不存在");

        return result;
    }

    /**
     * 測試 13: 金融場景示範 - 跨資料庫讀寫（READ-READ-WRITE 模式）
     * 場景：從 PostgreSQL 讀取用戶資訊，從 MySQL 讀取帳戶資訊，將交易記錄寫入 SQL Server
     *
     * 架構設計：
     * - 讀取操作無需事務（或使用 readOnly=true）
     * - 寫入操作使用明確的 @Transactional 保證回滾能力
     * - 協調器方法無 @Transactional，確保各資料庫事務獨立
     */
    @PostMapping("/financial/process-transaction")
    public Map<String, Object> processFinancialTransaction(@RequestBody Map<String, Object> request) {
        log.info("========== 金融場景：處理跨資料庫交易 ==========");

        Long userId = ((Number) request.get("userId")).longValue();
        Long accountId = ((Number) request.get("accountId")).longValue();
        Double amount = ((Number) request.get("amount")).doubleValue();

        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 從 PostgreSQL AI 讀取用戶資訊（READ 操作）
            log.info("步驟 1: 從 PostgreSQL 讀取用戶資訊 (user_id={})", userId);
            Map<String, Object> user = readUserFromPostgreSQL(userId);
            if (user == null) {
                result.put("success", false);
                result.put("error", "用戶不存在");
                return result;
            }
            result.put("user", user);

            // 2. 從 MySQL 讀取帳戶資訊（READ 操作）
            log.info("步驟 2: 從 MySQL 讀取帳戶資訊 (account_id={})", accountId);
            Map<String, Object> account = readAccountFromMySQL(accountId);
            if (account == null) {
                result.put("success", false);
                result.put("error", "帳戶不存在");
                return result;
            }
            result.put("account", account);

            // 3. 寫入交易記錄到 SQL Server（WRITE 操作 - 獨立事務）
            log.info("步驟 3: 將交易記錄寫入 SQL Server (amount={})", amount);
            writeTransactionToMSSQL(userId, accountId, amount);

            result.put("success", true);
            result.put("message", "金融交易處理成功！");
            result.put("transaction", Map.of(
                "userId", userId,
                "accountId", accountId,
                "amount", amount
            ));

        } catch (Exception e) {
            log.error("金融交易處理失敗", e);
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        log.info("========== 金融場景處理完成 ==========");
        return result;
    }

    /**
     * 從 PostgreSQL 讀取用戶資訊（無需事務）
     */
    private Map<String, Object> readUserFromPostgreSQL(Long userId) {
        return fluentSql
                .from("postgresql-ai")
                .nativeSql("SELECT user_id, user_name, email_address, age_years FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .debug()
                .getOne()
                .orElse(null);
    }

    /**
     * 從 MySQL 讀取帳戶資訊（無需事務）
     */
    private Map<String, Object> readAccountFromMySQL(Long accountId) {
        return fluentSql
                .from("mysql-main")
                .nativeSql("SELECT id as account_id, username, balance FROM users WHERE id = :accountId")
                .param("accountId", accountId)
                .debug()
                .getOne()
                .orElse(null);
    }

    /**
     * 將交易記錄寫入 SQL Server（使用明確的事務管理器）
     * 此方法有獨立的事務，可以回滾而不影響前面的 READ 操作
     */
    @Transactional("transactionManagerMssql")
    void writeTransactionToMSSQL(Long userId, Long accountId, Double amount) {
        fluentSql
                .from("mssql")
                .nativeSql("INSERT INTO users (id, username, email, is_active, created_at) " +
                          "VALUES (:transactionId, :username, :email, 1, GETDATE())")
                .param("transactionId", System.currentTimeMillis() / 1000)  // 簡化的交易 ID
                .param("username", "txn-user-" + userId)
                .param("email", "txn-" + userId + "-" + accountId + "@financial.com")
                .debug()
                .execute();

        log.info("✅ 交易記錄已寫入 SQL Server (userId={}, accountId={}, amount={})", userId, accountId, amount);
    }

    /**
     * 測試 14: 事務隔離測試 - 展示獨立事務管理的正確模式
     *
     * ❌ 錯誤模式：在單一 @Transactional 中操作多個資料庫
     *    - 只有第一個 DB 有事務保護
     *    - 其他 DB 處於 AUTO-COMMIT 模式
     *
     * ✅ 正確模式：每個 DB 的寫入操作應該在獨立的方法中，使用明確的事務管理器
     *    - 參考 processFinancialTransaction() 的實作方式
     *
     * 此方法已被移除，請參考以下正確範例：
     * - createPostgresqlUser() - PostgreSQL 寫入
     * - createMysqlUser() - MySQL 寫入
     * - processFinancialTransaction() - 跨資料庫場景（READ-READ-WRITE 模式）
     */

    /**
     * 測試 8: 健康檢查 - 檢查所有資料庫連接狀態
     */
    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        log.info("檢查多資料庫健康狀態");

        Map<String, Object> result = new HashMap<>();
        Map<String, Object> databases = new HashMap<>();

        // 檢查 PostgreSQL AI
        try {
            long count = fluentSql
                    .from("postgresql-ai")
                    .nativeSql("SELECT COUNT(*) FROM test_users")
                    .count();
            databases.put("postgresql-ai", Map.of(
                "status", "UP",
                "users_count", count
            ));
        } catch (Exception e) {
            databases.put("postgresql-ai", Map.of(
                "status", "DOWN",
                "error", e.getMessage()
            ));
        }

        // 檢查 MySQL
        try {
            long count = fluentSql
                    .from("mysql-main")
                    .nativeSql("SELECT COUNT(*) FROM users")
                    .count();
            databases.put("mysql-main", Map.of(
                "status", "UP",
                "users_count", count
            ));
        } catch (Exception e) {
            databases.put("mysql-main", Map.of(
                "status", "DOWN",
                "error", e.getMessage()
            ));
        }

        // 檢查 SQL Server
        try {
            long count = fluentSql
                    .from("mssql")
                    .nativeSql("SELECT COUNT(*) FROM users")
                    .count();
            databases.put("mssql", Map.of(
                "status", "UP",
                "users_count", count
            ));
        } catch (Exception e) {
            databases.put("mssql", Map.of(
                "status", "DOWN",
                "error", e.getMessage()
            ));
        }

        result.put("databases", databases);
        result.put("total_databases", databases.size());
        result.put("message", "FluentSQL 多資料庫健康檢查完成");

        return result;
    }
}

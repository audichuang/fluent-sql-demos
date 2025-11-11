package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.BaseFluentSqlTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 事務回滾驗證測試 - 確保金融行業所需的回滾能力
 *
 * 測試目標：
 * 1. 驗證每個資料庫的 INSERT/UPDATE/DELETE 操作都能正確回滾
 * 2. 確保使用明確的 @Transactional(transactionManager) 註解
 * 3. 驗證跨資料庫場景下，每個 DB 的事務獨立管理
 *
 * 注意：使用獨立的 TransactionTestHelper Bean 來避免 @Transactional 自我調用問題
 */
@TestPropertySource(properties = {
    "fluent.sql.instances.mysql-main.enabled=true",
    "fluent.sql.instances.mssql.enabled=true"
})
@Transactional(propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
@DisplayName("Transaction Rollback Integration Tests - Financial Industry Requirements")
class TransactionRollbackIT extends BaseFluentSqlTest {

    @Autowired
    private TransactionTestHelper txHelper;

    private static final String POSTGRESQL_AI = "postgresql-ai";
    private static final String MYSQL_MAIN = "mysql-main";
    private static final String MSSQL = "mssql";

    @BeforeEach
    @Override
    protected void setUp() {
        super.setUp();
        // 清理測試資料（如果存在）
        cleanupTestData();
    }

    /**
     * 清理測試資料
     */
    private void cleanupTestData() {
        try {
            fluentSql.from(POSTGRESQL_AI)
                    .nativeSql("DELETE FROM test_users WHERE user_id >= 9000")
                    .execute();
        } catch (Exception ignored) {
        }

        try {
            fluentSql.from(MYSQL_MAIN)
                    .nativeSql("DELETE FROM users WHERE id >= 9000")
                    .execute();
        } catch (Exception ignored) {
        }

        try {
            fluentSql.from(MSSQL)
                    .nativeSql("DELETE FROM users WHERE id >= 9000")
                    .execute();
        } catch (Exception ignored) {
        }
    }

    /**
     * 測試 PostgreSQL INSERT 回滾
     */
    @Test
    @DisplayName("PostgreSQL AI - INSERT 操作應該能夠回滾")
    void testPostgreSQLInsertRollback() {
        // Given: 記錄操作前的數量
        long countBefore = getUserCountPostgreSQL();

        // When: 嘗試插入並拋出異常觸發回滾
        assertThrows(RuntimeException.class, () -> {
            txHelper.insertAndRollbackPostgreSQL();
        });

        // Then: 驗證數據已回滾，數量不變
        long countAfter = getUserCountPostgreSQL();
        assertEquals(countBefore, countAfter,
                "PostgreSQL INSERT 應該回滾，資料數量應該不變");
    }

    /**
     * 測試 MySQL INSERT 回滾
     */
    @Test
    @DisplayName("MySQL - INSERT 操作應該能夠回滾")
    void testMySQLInsertRollback() {
        // Given: 記錄操作前的數量
        long countBefore = getUserCountMySQL();

        // When: 嘗試插入並拋出異常觸發回滾
        assertThrows(RuntimeException.class, () -> {
            txHelper.insertAndRollbackMySQL();
        });

        // Then: 驗證數據已回滾，數量不變
        long countAfter = getUserCountMySQL();
        assertEquals(countBefore, countAfter,
                "MySQL INSERT 應該回滾，資料數量應該不變");
    }

    /**
     * 測試 SQL Server INSERT 回滾
     */
    @Test
    @DisplayName("SQL Server - INSERT 操作應該能夠回滾")
    void testMSSQLInsertRollback() {
        // Given: 記錄操作前的數量
        long countBefore = getUserCountMSSQL();

        // When: 嘗試插入並拋出異常觸發回滾
        assertThrows(RuntimeException.class, () -> {
            txHelper.insertAndRollbackMSSQL();
        });

        // Then: 驗證數據已回滾，數量不變
        long countAfter = getUserCountMSSQL();
        assertEquals(countBefore, countAfter,
                "SQL Server INSERT 應該回滾，資料數量應該不變");
    }

    /**
     * 測試 PostgreSQL UPDATE 回滾
     */
    @Test
    @DisplayName("PostgreSQL AI - UPDATE 操作應該能夠回滾")
    void testPostgreSQLUpdateRollback() {
        // Given: 先插入測試資料
        txHelper.insertTestUserPostgreSQL(9002L, "Original Name PG");
        String originalName = getUserNamePostgreSQL(9002L);

        // When: 嘗試更新並拋出異常觸發回滾
        assertThrows(RuntimeException.class, () -> {
            txHelper.updateAndRollbackPostgreSQL(9002L);
        });

        // Then: 驗證數據已回滾，名稱不變
        String nameAfterRollback = getUserNamePostgreSQL(9002L);
        assertEquals(originalName, nameAfterRollback,
                "PostgreSQL UPDATE 應該回滾，資料應該維持原值");

        // Cleanup
        txHelper.deleteTestUserPostgreSQL(9002L);
    }

    /**
     * 測試 MySQL UPDATE 回滾
     */
    @Test
    @DisplayName("MySQL - UPDATE 操作應該能夠回滾")
    void testMySQLUpdateRollback() {
        // Given: 先插入測試資料
        txHelper.insertTestUserMySQL(9002L, "Original Name MySQL");
        String originalName = getUserNameMySQL(9002L);

        // When: 嘗試更新並拋出異常觸發回滾
        assertThrows(RuntimeException.class, () -> {
            txHelper.updateAndRollbackMySQL(9002L);
        });

        // Then: 驗證數據已回滾，名稱不變
        String nameAfterRollback = getUserNameMySQL(9002L);
        assertEquals(originalName, nameAfterRollback,
                "MySQL UPDATE 應該回滾，資料應該維持原值");

        // Cleanup
        txHelper.deleteTestUserMySQL(9002L);
    }

    /**
     * 測試 PostgreSQL DELETE 回滾
     */
    @Test
    @DisplayName("PostgreSQL AI - DELETE 操作應該能夠回滾")
    void testPostgreSQLDeleteRollback() {
        // Given: 先插入測試資料
        txHelper.insertTestUserPostgreSQL(9003L, "Delete Test PG");
        assertTrue(userExistsPostgreSQL(9003L), "測試資料應該存在");

        // When: 嘗試刪除並拋出異常觸發回滾
        assertThrows(RuntimeException.class, () -> {
            txHelper.deleteAndRollbackPostgreSQL(9003L);
        });

        // Then: 驗證數據已回滾，資料仍存在
        assertTrue(userExistsPostgreSQL(9003L),
                "PostgreSQL DELETE 應該回滾，資料應該仍然存在");

        // Cleanup
        txHelper.deleteTestUserPostgreSQL(9003L);
    }

    /**
     * 測試 MySQL DELETE 回滾
     */
    @Test
    @DisplayName("MySQL - DELETE 操作應該能夠回滾")
    void testMySQLDeleteRollback() {
        // Given: 先插入測試資料
        txHelper.insertTestUserMySQL(9003L, "Delete Test MySQL");
        assertTrue(userExistsMySQL(9003L), "測試資料應該存在");

        // When: 嘗試刪除並拋出異常觸發回滾
        assertThrows(RuntimeException.class, () -> {
            txHelper.deleteAndRollbackMySQL(9003L);
        });

        // Then: 驗證數據已回滾，資料仍存在
        assertTrue(userExistsMySQL(9003L),
                "MySQL DELETE 應該回滾，資料應該仍然存在");

        // Cleanup
        txHelper.deleteTestUserMySQL(9003L);
    }

    // ==================== Helper Methods ====================

    private long getUserCountPostgreSQL() {
        return fluentSql.from(POSTGRESQL_AI)
                .nativeSql("SELECT COUNT(*) FROM test_users")
                .count();
    }

    private long getUserCountMySQL() {
        return fluentSql.from(MYSQL_MAIN)
                .nativeSql("SELECT COUNT(*) FROM users")
                .count();
    }

    private long getUserCountMSSQL() {
        return fluentSql.from(MSSQL)
                .nativeSql("SELECT COUNT(*) as cnt FROM users")
                .count();
    }

    private String getUserNamePostgreSQL(Long userId) {
        return fluentSql.from(POSTGRESQL_AI)
                .nativeSql("SELECT user_name FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .getOne()
                .map(m -> (String) m.get("user_name"))
                .orElse(null);
    }

    private String getUserNameMySQL(Long userId) {
        return fluentSql.from(MYSQL_MAIN)
                .nativeSql("SELECT username FROM users WHERE id = :userId")
                .param("userId", userId)
                .getOne()
                .map(m -> (String) m.get("username"))
                .orElse(null);
    }

    private boolean userExistsPostgreSQL(Long userId) {
        long count = fluentSql.from(POSTGRESQL_AI)
                .nativeSql("SELECT COUNT(*) FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .count();
        return count > 0;
    }

    private boolean userExistsMySQL(Long userId) {
        long count = fluentSql.from(MYSQL_MAIN)
                .nativeSql("SELECT COUNT(*) FROM users WHERE id = :userId")
                .param("userId", userId)
                .count();
        return count > 0;
    }
}

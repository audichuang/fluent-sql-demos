package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.BaseFluentSqlTest;
import io.github.audichuang.fluentsql.entity.TestUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 多資料庫測試
 * 驗證不同資料庫方言的相容性
 */
class MultiDatabaseIT extends BaseFluentSqlTest {

    @Test
    @DisplayName("基本查詢：跨資料庫相容性")
    void testBasicQueryCompatibility() {
        enableDebug();

        List<TestUser> users = fluentSql
            .sqlFile("test/dynamic_conditions")
            .param("name", "%John%")
            .orderBy("user_id ASC")
            .as(TestUser.class)
            .getList();

        String debugInfo = debug();

        // 基本功能應該在所有資料庫上運作
        assertDebugContains("SELECT");
        assertDebugContains("FROM test_users");
        assertNotNull(users);

        // 驗證 Debug 資訊完整
        assertDebugContains("[原始SQL]");
        assertDebugContains("[處理後SQL]");
        assertDebugContains("[最終SQL]");
    }

    @Test
    @DisplayName("分頁語法：資料庫特定方言")
    @EnabledIfSystemProperty(named = "test.database", matches = "postgresql")
    void testPostgreSQLPagination() {
        enableDebug();

        String postgreSQLPagination = """
            SELECT user_id::varchar, user_name, created_at::date
            FROM test_users
            WHERE is_active = :active
            ORDER BY user_id
            LIMIT :limit OFFSET :offset
            """;

        Map<String, Object> params = new HashMap<>();
        params.put("active", true);
        params.put("limit", 5);
        params.put("offset", 2);

        List<Map<String, Object>> result = fluentSql
            .nativeSql(postgreSQLPagination)
            .paramMap(params)
            .getList();

        long count = fluentSql
            .nativeSql(postgreSQLPagination)
            .paramMap(params)
            .count();

        String debugInfo = debug();

        // 驗證 PostgreSQL 特有功能
        assertDebugContains("::varchar");
        assertDebugContains("::date");

        // COUNT 查詢應該移除分頁
        assertTrue(debugInfo.contains("SELECT COUNT(*)"));
        assertDebugNotContains("LIMIT :limit");

        assertNotNull(result);
        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("SQL Server 分頁語法")
    @EnabledIfSystemProperty(named = "test.database", matches = "sqlserver")
    void testSQLServerPagination() {
        enableDebug();

        String sqlServerPagination = """
            SELECT user_id, user_name, created_at
            FROM test_users
            WHERE is_active = @active
            ORDER BY user_id
            OFFSET @offset ROWS FETCH NEXT @limit ROWS ONLY
            """;

        Map<String, Object> params = new HashMap<>();
        params.put("active", true);
        params.put("limit", 10);
        params.put("offset", 5);

        long count = fluentSql
            .nativeSql(sqlServerPagination)
            .paramMap(params)
            .count();

        String debugInfo = debug();

        // 驗證 SQL Server OFFSET/FETCH 語法被正確移除
        assertDebugContains("SELECT COUNT(*)");
        assertDebugNotContains("FETCH NEXT");
        assertDebugNotContains("ROWS ONLY");

        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("MySQL 分頁語法")
    @EnabledIfSystemProperty(named = "test.database", matches = "mysql")
    void testMySQLPagination() {
        enableDebug();

        String mysqlPagination = """
            SELECT user_id, user_name, created_at
            FROM test_users
            WHERE is_active = ?
            ORDER BY user_id
            LIMIT ? OFFSET ?
            """;

        Map<String, Object> params = new HashMap<>();
        params.put("active", true);
        params.put("limit", 8);
        params.put("offset", 3);

        long count = fluentSql
            .nativeSql(mysqlPagination)
            .paramMap(params)
            .count();

        String debugInfo = debug();

        // 驗證 MySQL LIMIT/OFFSET 被正確移除
        assertDebugContains("SELECT COUNT(*)");
        assertDebugNotContains("LIMIT ?");

        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("交易處理：跨資料庫一致性")
    void testTransactionConsistency() {
        enableDebug();

        // 測試更新操作的交易處理
        Map<String, Object> params = new HashMap<>();
        params.put("newEmail", "updated@example.com");
        params.put("userId", 1L);

        int affected = fluentSql
            .nativeSql("UPDATE test_users SET email_address = :newEmail WHERE user_id = :userId")
            .paramMap(params)
            .update();

        String debugInfo = debug();

        // 驗證交易操作
        assertDebugContains("UPDATE");
        assertTrue(affected >= 0);
    }

    @Test
    @DisplayName("類型轉換：資料庫特定處理")
    void testDatabaseSpecificTypeCasting() {
        enableDebug();

        // 通用的類型轉換查詢
        String typeCastingQuery = """
            SELECT
                user_id,
                user_name,
                CAST(age_years AS VARCHAR(10)) as age_string,
                CAST(created_at AS DATE) as created_date
            FROM test_users
            WHERE user_id = :userId
            """;

        Map<String, Object> params = new HashMap<>();
        params.put("userId", 1L);

        List<Map<String, Object>> result = fluentSql
            .nativeSql(typeCastingQuery)
            .paramMap(params)
            .getList();

        String debugInfo = debug();

        // 驗證類型轉換查詢
        assertDebugContains("CAST");
        assertNotNull(result);

        if (!result.isEmpty()) {
            Map<String, Object> row = result.get(0);
            assertTrue(row.containsKey("age_string") || row.containsKey("AGE_STRING"));
            assertTrue(row.containsKey("created_date") || row.containsKey("CREATED_DATE"));
        }
    }

    @Test
    @DisplayName("連接查詢：JOIN 語法相容性")
    void testJoinQueryCompatibility() {
        enableDebug();

        String joinQuery = """
            SELECT
                u.user_id,
                u.user_name,
                p.product_name,
                p.price
            FROM test_users u
            LEFT JOIN test_products p ON u.user_id = p.created_by
            WHERE u.is_active = :active
            ORDER BY u.user_id, p.product_id
            """;

        Map<String, Object> params = new HashMap<>();
        params.put("active", true);

        List<Map<String, Object>> result = fluentSql
            .nativeSql(joinQuery)
            .paramMap(params)
            .getList();

        String debugInfo = debug();

        // 驗證 JOIN 查詢
        assertDebugContains("LEFT JOIN");
        assertDebugContains("test_products");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Debug 模式：多資料庫一致性")
    void testDebugModeConsistency() {
        enableDebug();

        // 執行包含動態條件的複雜查詢
        Map<String, Object> params = new HashMap<>();
        params.put("name", "%test%");
        params.put("minAge", 18);
        params.put("active", true);

        List<TestUser> users = fluentSql
            .sqlFile("test/dynamic_conditions")
            .paramMap(params)
            .enhancedMode()
            .orderBy("user_id DESC")
            .as(TestUser.class)
            .getList();

        String debugInfo = debug();

        // 驗證 Debug 資訊的一致性
        assertDebugContains("[原始SQL]");
        assertDebugContains("[動態條件]");
        assertDebugContains("[處理後SQL]");
        assertDebugContains("[最終SQL]");
        assertDebugContains("[輸入參數]");

        // 驗證條件處理
        assertTrue(debugInfo.contains("✓啟用") || debugInfo.contains("✗停用"));

        assertNotNull(users);
    }

}
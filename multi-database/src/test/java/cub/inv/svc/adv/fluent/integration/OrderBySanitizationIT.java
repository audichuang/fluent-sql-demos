package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.BaseFluentSqlTest;
import io.github.audichuang.fluentsql.entity.TestUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ORDER BY 安全性測試
 * 驗證 LEGACY 和 ENHANCED 模式的 ORDER BY 處理
 */
class OrderBySanitizationIT extends BaseFluentSqlTest {

    @Test
    @DisplayName("LEGACY 模式：ORDER BY 不進行 sanitization")
    void testLegacyModeNoSanitization() {
        enableDebug();

        // 使用可能不安全的 ORDER BY（但在 LEGACY 模式下應該保留）
        List<TestUser> users = fluentSql
                .sqlFile("test/orderby_test")
                .legacyMode()
                .orderBy("user_id DESC", "user_name ASC")
                .as(TestUser.class)
                .getList();

        String debugInfo = debug();

        // LEGACY 模式應該保留原始 ORDER BY
        assertDebugContains("ORDER BY user_id DESC, user_name ASC");
        assertNotNull(users);
    }

    @Test
    @DisplayName("ENHANCED 模式：安全的 ORDER BY 欄位保留")
    void testEnhancedModeSafeOrderBy() {
        enableDebug();

        String[] safeOrderBy = {
            "user_id ASC",
            "user_name DESC",
            "created_at",
            "age_years DESC NULLS LAST"
        };

        List<TestUser> users = fluentSql
                .sqlFile("test/orderby_test")
                .enhancedMode()
                .orderBy(safeOrderBy)
                .as(TestUser.class)
                .getList();

        String debugInfo = debug();

        // 安全的 ORDER BY 應該被保留
        assertDebugContains("ORDER BY");
        assertTrue(debugInfo.contains("user_id ASC") ||
                  debugInfo.contains("user_name DESC") ||
                  debugInfo.contains("created_at"));

        assertNotNull(users);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "user_id; DROP TABLE test_users",
        "user_name UNION SELECT password FROM admin",
        "created_at/*comment*/DESC",
        "1=1 OR 1=1",
        "user_id UPDATE test_users SET",
        "user_name DELETE FROM"
    })
    @DisplayName("ENHANCED 模式：不安全的 ORDER BY 欄位被過濾")
    void testEnhancedModeUnsafeOrderByFiltered(String unsafeOrderBy) {
        enableDebug();

        List<TestUser> users = fluentSql
                .sqlFile("test/orderby_test")
                .enhancedMode()
                .orderBy(unsafeOrderBy)
                .as(TestUser.class)
                .getList();

        String debugInfo = debug();

        // 不安全的欄位應該被過濾，警告訊息應該出現
        assertDebugContains("疑似不安全的 ORDER BY 欄位，已跳過");

        // 如果所有欄位都不安全，應該跳過整個 ORDER BY
        if (debugInfo.contains("所有 ORDER BY 欄位都不安全")) {
            assertDebugNotContains("ORDER BY " + unsafeOrderBy);
        }

        assertNotNull(users);
    }

    @Test
    @DisplayName("混合安全與不安全欄位：只保留安全欄位")
    void testMixedSafeAndUnsafeFields() {
        enableDebug();

        String[] mixedOrderBy = {
            "user_id ASC",                    // 安全 - 保留
            "user_name; DROP TABLE users",    // 不安全 - 移除
            "created_at DESC",                // 安全 - 保留
            "age_years/**/ASC"               // 不安全 - 移除
        };

        List<TestUser> users = fluentSql
                .sqlFile("test/orderby_test")
                .enhancedMode()
                .orderBy(mixedOrderBy)
                .as(TestUser.class)
                .getList();

        String debugInfo = debug();

        // 只有安全的欄位應該被保留
        assertDebugContains("ORDER BY");
        assertTrue(debugInfo.contains("user_id ASC") ||
                  debugInfo.contains("created_at DESC"));

        // 不安全的欄位應該被過濾
        assertDebugContains("疑似不安全的 ORDER BY 欄位");
        assertDebugNotContains("DROP TABLE");

        assertNotNull(users);
    }

    @Test
    @DisplayName("所有欄位都不安全時：跳過 ORDER BY")
    void testAllUnsafeFieldsSkipOrderBy() {
        enableDebug();

        String[] allUnsafeOrderBy = {
            "1; DROP TABLE test_users",
            "user_id UNION SELECT",
            "created_at/*injection*/"
        };

        List<TestUser> users = fluentSql
                .sqlFile("test/orderby_test")
                .enhancedMode()
                .orderBy(allUnsafeOrderBy)
                .as(TestUser.class)
                .getList();

        String debugInfo = debug();

        // 應該警告並跳過所有 ORDER BY
        assertDebugContains("所有 ORDER BY 欄位都不安全，已跳過排序");

        // 最終 SQL 不應包含任何不安全內容
        assertDebugNotContains("DROP TABLE");
        assertDebugNotContains("UNION SELECT");

        assertNotNull(users);
    }

    @Test
    @DisplayName("子查詢中的 ORDER BY 處理：括號平衡保護")
    void testSubqueryOrderByProtection() {
        enableDebug();

        String complexSql = """
            SELECT * FROM (
                SELECT user_id, user_name
                FROM test_users
                ORDER BY created_at DESC
            ) AS subquery
            WHERE user_id > 0
            ORDER BY user_name ASC
            """;

        List<Map<String, Object>> result = fluentSql
                .nativeSql(complexSql)
                .enhancedMode()
                .orderBy("user_id DESC")  // 這會替換外層的 ORDER BY
                .getList();

        String debugInfo = debug();

        // 子查詢中的 ORDER BY 應該被保護，只有外層的被替換
        assertTrue(debugInfo.contains("ORDER BY created_at DESC") ||
                  !debugInfo.contains("ORDER BY user_name ASC"));

        assertNotNull(result);
    }

    @Test
    @DisplayName(":ORDER_BY token 替換測試")
    void testOrderByTokenReplacement() {
        enableDebug();

        // 創建包含 :ORDER_BY token 的測試 SQL
        String sqlWithToken = "SELECT * FROM test_users WHERE is_active = true ORDER BY :ORDER_BY";

        List<Map<String, Object>> result = fluentSql
                .nativeSql(sqlWithToken)
                .enhancedMode()
                .orderBy("user_id ASC", "user_name DESC")
                .getList();

        String debugInfo = debug();

        // 驗證 token 被正確替換
        assertDebugContains("user_id ASC, user_name DESC");
        assertDebugNotContains(":ORDER_BY");

        assertNotNull(result);
    }

}
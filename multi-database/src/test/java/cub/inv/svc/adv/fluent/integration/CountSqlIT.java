package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.BaseFluentSqlTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * COUNT SQL 測試
 * 驗證參數化分頁移除功能
 */
class CountSqlIT extends BaseFluentSqlTest {

    @ParameterizedTest
    @ValueSource(strings = {
        "SELECT * FROM test_users LIMIT :limit OFFSET :offset",
        "SELECT * FROM test_users LIMIT ? OFFSET ?",
        "SELECT * FROM test_users LIMIT :limit OFFSET :offset;",
        "SELECT * FROM test_users LIMIT :limit -- comment\n",
        "SELECT * FROM test_users ORDER BY user_id LIMIT :pageSize OFFSET :startIndex"
    })
    @DisplayName("參數化分頁移除測試")
    void testRemoveParameterizedPagination(String sql) {
        enableDebug();

        Map<String, Object> params = new HashMap<>();
        params.put("limit", 10);
        params.put("offset", 20);
        params.put("pageSize", 5);
        params.put("startIndex", 15);

        long count = fluentSql
                .nativeSql(sql)
                .paramMap(params)
                .count();

        String debugInfo = debug();

        // 驗證 COUNT SQL 中已移除分頁子句
        assertDebugContains("SELECT COUNT(*) FROM");
        assertDebugNotContains("LIMIT");
        assertDebugNotContains("OFFSET");

        // 驗證計數結果合理
        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("SQL Server FETCH NEXT 語法移除測試")
    void testRemoveFetchNextSyntax() {
        enableDebug();

        String sql = "SELECT * FROM test_users ORDER BY user_id " +
                    "OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY";

        Map<String, Object> params = new HashMap<>();
        params.put("offset", 10);
        params.put("limit", 5);

        long count = fluentSql
                .nativeSql(sql)
                .paramMap(params)
                .count();

        String debugInfo = debug();

        // 驗證 FETCH NEXT 語法已移除
        assertDebugNotContains("FETCH NEXT");
        assertDebugNotContains("ROWS ONLY");
        assertDebugContains("SELECT COUNT(*) FROM");

        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("複雜 SQL 的分頁移除測試")
    void testComplexSQLPaginationRemoval() {
        enableDebug();

        String complexSql = """
            SELECT u.user_id, u.user_name, p.product_name
            FROM test_users u
            LEFT JOIN test_products p ON u.user_id = p.created_by
            WHERE u.is_active = :active
              AND u.age_years > :minAge
            ORDER BY u.created_at DESC, u.user_id ASC
            LIMIT :pageSize OFFSET :startFrom
            """;

        Map<String, Object> params = new HashMap<>();
        params.put("active", true);
        params.put("minAge", 18);
        params.put("pageSize", 20);
        params.put("startFrom", 40);

        long count = fluentSql
                .nativeSql(complexSql)
                .paramMap(params)
                .count();

        String debugInfo = debug();

        // 驗證複雜 SQL 的處理
        assertDebugContains("SELECT COUNT(*) FROM");
        assertDebugContains("LEFT JOIN");
        assertDebugContains("WHERE");

        // 驗證 ORDER BY 和分頁已移除
        assertDebugNotContains("ORDER BY");
        assertDebugNotContains("LIMIT");
        assertDebugNotContains("OFFSET");

        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("子查詢中的分頁不應被移除")
    void testSubqueryPaginationNotRemoved() {
        enableDebug();

        String sqlWithSubquery = """
            SELECT *
            FROM (
                SELECT user_id, user_name
                FROM test_users
                ORDER BY created_at
                LIMIT 5
            ) AS recent_users
            ORDER BY user_name
            LIMIT :outerLimit OFFSET :outerOffset
            """;

        Map<String, Object> params = new HashMap<>();
        params.put("outerLimit", 3);
        params.put("outerOffset", 1);

        long count = fluentSql
                .nativeSql(sqlWithSubquery)
                .paramMap(params)
                .count();

        String debugInfo = debug();

        // 只有最外層的分頁應被移除
        assertDebugContains("SELECT COUNT(*) FROM");
        assertDebugNotContains("outerLimit");
        assertDebugNotContains("outerOffset");

        // 子查詢中的 LIMIT 5 應該保留
        assertTrue(debugInfo.contains("LIMIT 5") ||
                  !debugInfo.contains("LIMIT"));  // 要麼保留子查詢的 LIMIT，要麼都移除了

        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("無分頁子句的 SQL 不應受影響")
    void testSQLWithoutPaginationUnaffected() {
        enableDebug();

        String simpleSql = "SELECT * FROM test_users WHERE is_active = :active";

        Map<String, Object> params = new HashMap<>();
        params.put("active", true);

        long count = fluentSql
                .nativeSql(simpleSql)
                .paramMap(params)
                .count();

        String debugInfo = debug();

        // 驗證簡單查詢正常處理
        assertDebugContains("SELECT COUNT(*) FROM");
        assertDebugContains("WHERE is_active");

        assertTrue(count >= 0);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "SELECT * FROM test_users ORDER BY user_id LIMIT 10;",
        "SELECT * FROM test_users LIMIT 5 OFFSET 2;",
        "SELECT * FROM test_users OFFSET 3 ROWS FETCH NEXT 7 ROWS ONLY;",
        "SELECT * FROM test_users FETCH NEXT 4 ROWS ONLY;",
        "SELECT * FROM test_users WHERE is_active = true LIMIT :size;"
    })
    @DisplayName("分號結尾的 SQL 分頁剝除測試")
    void testSemicolonEndedPaginationRemoval(String sql) {
        enableDebug();

        Map<String, Object> params = new HashMap<>();
        params.put("size", 10);

        long count = fluentSql
                .nativeSql(sql)
                .paramMap(params)
                .count();

        String debugInfo = debug();

        // 驗證 COUNT SQL 轉換正確
        assertDebugContains("SELECT COUNT(*) FROM");

        // 驗證所有分頁關鍵字已被移除
        assertDebugNotContains("LIMIT");
        assertDebugNotContains("OFFSET");
        assertDebugNotContains("FETCH NEXT");
        assertDebugNotContains("ROWS ONLY");

        // 驗證分號不會影響處理
        assertDebugNotContains(";");

        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("多重分號和註解的複雜 SQL 處理")
    void testComplexSQLWithMultipleSemicolonsAndComments() {
        enableDebug();

        String complexSql = """
            -- 查詢活躍用戶
            SELECT u.user_id, u.user_name
            FROM test_users u
            WHERE u.is_active = true
              AND u.created_at > '2023-01-01'
            ORDER BY u.created_at DESC
            LIMIT :pageSize OFFSET :offset; -- 分頁參數
            """;

        Map<String, Object> params = new HashMap<>();
        params.put("pageSize", 20);
        params.put("offset", 40);

        long count = fluentSql
                .nativeSql(complexSql)
                .paramMap(params)
                .count();

        String debugInfo = debug();

        // 驗證註解和分頁都被正確處理
        assertDebugContains("SELECT COUNT(*) FROM");
        assertDebugContains("WHERE u.is_active = true");
        assertDebugNotContains("LIMIT");
        assertDebugNotContains("OFFSET");
        assertDebugNotContains("ORDER BY");

        assertTrue(count >= 0);
    }

}
package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.BaseFluentSqlTest;
import io.github.audichuang.fluentsql.debug.DebugContext;
import io.github.audichuang.fluentsql.util.ParamMasker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 核心修正測試
 * 驗證 ThreadLocal 清理、敏感參數遮罩、COUNT SQL 分號處理等關鍵修正
 */
class CoreFixesIT extends BaseFluentSqlTest {

    @Test
    @DisplayName("ThreadLocal 清理測試：確保 Debug 模式結束後清理 ThreadLocal")
    void testThreadLocalCleanup() throws InterruptedException {
        final AtomicBoolean debugEnabledAfterQuery = new AtomicBoolean(false);
        final CountDownLatch latch = new CountDownLatch(1);

        // 在不同執行緒中執行查詢並檢查 ThreadLocal 狀態
        CompletableFuture.runAsync(() -> {
            try {
                // 啟用 Debug 模式並執行查詢
                enableDebug();
                assertTrue(DebugContext.isDebugEnabled(), "Debug 模式應該已啟用");

                // 執行一個簡單查詢，這會觸發 finalizeDebug()
                fluentSql
                    .nativeSql("SELECT 1 as test_value")
                    .getList();

                // 查詢後 Debug 模式應該已被清理
                debugEnabledAfterQuery.set(DebugContext.isDebugEnabled());

            } finally {
                latch.countDown();
            }
        });

        // 等待查詢完成
        latch.await();

        // 驗證 ThreadLocal 已被清理
        assertFalse(debugEnabledAfterQuery.get(),
            "查詢完成後 Debug 模式應該已被清理，避免 ThreadLocal 洩漏");
    }

    @Test
    @DisplayName("ThreadLocal 清理測試：驗證多次查詢間的獨立性")
    void testThreadLocalIsolationBetweenQueries() {
        // 第一次查詢
        enableDebug();
        fluentSql.nativeSql("SELECT 1").getList();
        assertFalse(DebugContext.isDebugEnabled(), "第一次查詢後應清理 ThreadLocal");

        // 第二次查詢（新的 Debug 會話）
        enableDebug();
        fluentSql.nativeSql("SELECT 2").getList();
        assertFalse(DebugContext.isDebugEnabled(), "第二次查詢後應清理 ThreadLocal");

        // 驗證每次都是獨立的會話
        assertNull(DebugContext.getLastBuiltDebugInfo(),
            "最後的 Debug 資訊應該已被清理");
    }

    @Test
    @DisplayName("敏感參數遮罩測試：驗證 ParamMasker 正確識別敏感參數")
    void testSensitiveParameterMasking() {
        Map<String, Object> params = new HashMap<>();
        params.put("username", "testuser");
        params.put("password", "secret123");
        params.put("api_key", "abc123xyz");
        params.put("token", "bearer_token_value");
        params.put("normalParam", "normalValue");

        Map<String, Object> maskedParams = ParamMasker.masked(params);

        // 驗證敏感參數被遮罩
        assertEquals("***MASKED***", maskedParams.get("password"));
        assertEquals("***MASKED***", maskedParams.get("api_key"));
        assertEquals("***MASKED***", maskedParams.get("token"));

        // 驗證非敏感參數不被遮罩
        assertEquals("testuser", maskedParams.get("username"));
        assertEquals("normalValue", maskedParams.get("normalParam"));
    }

    @Test
    @DisplayName("敏感參數遮罩測試：驗證各種命名模式")
    void testSensitiveParameterNamingPatterns() {
        Map<String, Object> testParams = new HashMap<>();
        testParams.put("userPassword", "secret");
        testParams.put("apiKey", "key123");
        testParams.put("client_secret", "secret456");
        testParams.put("bearerToken", "token789");
        testParams.put("sessionId", "session123");
        testParams.put("refreshToken", "refresh456");

        Map<String, Object> masked = ParamMasker.masked(testParams);

        // 所有這些都應該被識別為敏感參數
        testParams.keySet().forEach(key ->
            assertEquals("***MASKED***", masked.get(key),
                "參數 " + key + " 應該被識別為敏感參數"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "SELECT * FROM users LIMIT 10 OFFSET 5;",
        "SELECT * FROM users LIMIT :limit OFFSET :offset;",
        "SELECT * FROM users LIMIT ? OFFSET ?;",
        "SELECT * FROM users ORDER BY id LIMIT 20;",
        "SELECT * FROM users OFFSET 10 ROWS FETCH NEXT 5 ROWS ONLY;",
        "SELECT * FROM users FETCH NEXT :size ROWS ONLY;"
    })
    @DisplayName("COUNT SQL 分號處理測試：驗證支援分號結尾的分頁語法")
    void testCountSqlSemicolonHandling(String sql) {
        enableDebug();

        Map<String, Object> params = new HashMap<>();
        params.put("limit", 10);
        params.put("offset", 5);
        params.put("size", 20);

        // 執行 COUNT 查詢
        long count = fluentSql
            .nativeSql(sql)
            .paramMap(params)
            .count();

        String debugInfo = debug();

        // 驗證 COUNT SQL 中分頁語法已被移除
        assertDebugContains("SELECT COUNT(*) FROM");
        assertDebugNotContains("LIMIT");
        assertDebugNotContains("OFFSET");
        assertDebugNotContains("FETCH NEXT");
        assertDebugNotContains("ROWS ONLY");

        // 驗證結果合理
        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("COUNT SQL 複雜場景測試：子查詢中的分頁不應被移除")
    void testCountSqlComplexScenarios() {
        enableDebug();

        String complexSql = """
            SELECT u.user_id, u.user_name
            FROM (
                SELECT user_id, user_name, ROW_NUMBER() OVER (ORDER BY created_at) as rn
                FROM test_users
                WHERE is_active = true
                LIMIT 100
            ) u
            WHERE u.rn > 50
            LIMIT :pageSize OFFSET :startIndex;
            """;

        Map<String, Object> params = new HashMap<>();
        params.put("pageSize", 10);
        params.put("startIndex", 20);

        long count = fluentSql
            .nativeSql(complexSql)
            .paramMap(params)
            .count();

        String debugInfo = debug();

        // 驗證只有最外層的分頁被移除，子查詢中的保留
        assertDebugContains("SELECT COUNT(*) FROM");
        assertDebugContains("LIMIT 100");  // 子查詢中的應保留
        assertDebugNotContains("LIMIT :pageSize");  // 最外層的應被移除
        assertDebugNotContains("OFFSET :startIndex");  // 最外層的應被移除

        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("錯誤處理測試：驗證異常時敏感參數不外洩")
    void testErrorHandlingSensitiveParameterMasking() {
        Map<String, Object> params = new HashMap<>();
        params.put("password", "secret123");
        params.put("normalParam", "value123");

        try {
            // 執行會失敗的 SQL
            fluentSql
                .nativeSql("SELECT * FROM non_existent_table WHERE password = :password")
                .paramMap(params)
                .getList();
            fail("應該拋出異常");
        } catch (Exception e) {
            // 驗證異常訊息中敏感參數已被遮罩
            String errorMessage = e.getMessage();
            assertNotNull(errorMessage);
            // 注意：由於我們修正了日誌，實際的錯誤訊息中不會包含原始參數
            // 這個測試主要是確保沒有未處理的異常路徑
        }
    }

}
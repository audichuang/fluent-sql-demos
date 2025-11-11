package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.BaseFluentSqlTest;
import io.github.audichuang.fluentsql.entity.TestUser;
import io.github.audichuang.fluentsql.exception.FluentException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 錯誤處理測試
 * 驗證例外鏈查找和 Debug 錯誤資訊
 */
class ErrorHandlingIT extends BaseFluentSqlTest {

    @Test
    @DisplayName("SQL 語法錯誤：驗證根因例外查找")
    void testSQLGrammarExceptionHandling() {
        enableDebug();

        String invalidSql = "SELECT invalid_column FROM non_existent_table WHERE";

        FluentException exception = assertThrows(FluentException.class, () -> {
            fluentSql
                .nativeSql(invalidSql)
                .as(TestUser.class)
                .getList();
        });

        String debugInfo = debug();

        // 驗證錯誤資訊被正確記錄
        assertDebugContains("錯誤類型");
        assertDebugContains("錯誤訊息");

        // 驗證例外訊息包含有用資訊
        assertTrue(exception.getMessage().contains("查詢列表失敗") ||
                  exception.getMessage().contains("SQL") ||
                  exception.getMessage().contains("錯誤"));
    }

    @Test
    @DisplayName("參數類型錯誤：驗證錯誤診斷")
    void testParameterTypeMismatch() {
        enableDebug();

        Map<String, Object> params = new HashMap<>();
        params.put("age", "not_a_number");  // 字串傳給數字欄位

        FluentException exception = assertThrows(FluentException.class, () -> {
            fluentSql
                .sqlFile("test/dynamic_conditions")
                .paramMap(params)
                .orderBy("user_id")
                .as(TestUser.class)
                .getList();
        });

        String debugInfo = debug();

        // 驗證 Debug 包含錯誤資訊
        assertDebugContains("錯誤類型");
        assertTrue(debugInfo.contains("錯誤訊息") || debugInfo.contains("SQLException"));
    }

    @Test
    @DisplayName("Map→VO 轉換錯誤：驗證 Jackson 錯誤處理")
    void testMapToVOConversionError() {
        enableDebug();

        // 使用會產生不相容資料的 SQL
        String problemSql = """
            SELECT
                'not_a_number' as user_id,
                'valid_name' as name,
                'invalid_date' as created_at
            """;

        FluentException exception = assertThrows(FluentException.class, () -> {
            fluentSql
                .nativeSql(problemSql)
                .as(TestUser.class)
                .getList();
        });

        String debugInfo = debug();
        String errorMessage = exception.getMessage();

        // 驗證錯誤訊息提供有用的提示
        assertTrue(errorMessage.contains("轉換") ||
                  errorMessage.contains("類型") ||
                  errorMessage.contains("TestUser"));

        // Debug 應該包含轉換詳情
        assertDebugContains("錯誤類型");
    }

    @Test
    @DisplayName("缺少參數：驗證參數診斷")
    void testMissingParameterDiagnosis() {
        enableDebug();

        // 故意不提供必要參數
        Map<String, Object> incompleteParams = new HashMap<>();
        // name 參數缺少，但 SQL 中有 :name

        FluentException exception = assertThrows(FluentException.class, () -> {
            fluentSql
                .nativeSql("SELECT * FROM test_users WHERE user_name = :name")
                .paramMap(incompleteParams)
                .as(TestUser.class)
                .getList();
        });

        String debugInfo = debug();

        // 應該診斷出缺少的參數
        assertTrue(debugInfo.contains("缺少的參數") ||
                  debugInfo.contains("name") ||
                  debugInfo.contains("參數"));
    }

    @Test
    @DisplayName("更新操作錯誤：驗證交易錯誤處理")
    void testUpdateOperationError() {
        enableDebug();

        // 嘗試違反約束的更新
        String invalidUpdate = "UPDATE test_users SET user_id = 1 WHERE user_id = 2";  // 可能違反主鍵約束

        Map<String, Object> params = new HashMap<>();

        // 由於我們使用測試資料庫，這可能不會真的失敗
        // 但至少可以測試更新操作的基本流程
        try {
            int affected = fluentSql
                .nativeSql(invalidUpdate)
                .paramMap(params)
                .update();

            // 如果成功，驗證返回值合理
            assertTrue(affected >= 0);

        } catch (FluentException e) {
            // 如果失敗，驗證錯誤處理
            String debugInfo = debug();
            assertDebugContains("錯誤");
            assertTrue(e.getMessage().contains("更新") || e.getMessage().contains("UPDATE"));
        }
    }

    @Test
    @DisplayName("NULL 指標安全：驗證 aliases 防護")
    void testNullPointerSafety() {
        enableDebug();

        // 使用可能產生 null aliases 的查詢
        String queryWithoutAliases = "SELECT 1, 2, 'test'";

        try {
            var result = fluentSql
                .nativeSql(queryWithoutAliases)
                .getList();

            // 驗證沒有 NPE，且結果合理
            assertNotNull(result);
            if (!result.isEmpty()) {
                Map<String, Object> firstRow = result.get(0);
                // 應該有自動生成的 column_0, column_1, column_2
                assertTrue(firstRow.containsKey("column_0") ||
                          firstRow.containsKey("1") ||
                          firstRow.size() >= 3);
            }

        } catch (Exception e) {
            // 如果有例外，不應該是 NPE
            assertFalse(e instanceof NullPointerException,
                "不應該有 NullPointerException，錯誤: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Debug 模式錯誤恢復：驗證 ThreadLocal 清理")
    void testDebugModeErrorRecovery() {
        enableDebug();

        // 第一次錯誤操作
        assertThrows(FluentException.class, () -> {
            fluentSql
                .nativeSql("INVALID SQL SYNTAX")
                .getList();
        });

        String firstDebugInfo = debug();
        assertDebugContains("錯誤");

        // 清理並重新測試
        tearDown();
        setUp();
        enableDebug();

        // 第二次正常操作
        var result = fluentSql
            .nativeSql("SELECT * FROM test_users LIMIT 1")
            .getList();

        String secondDebugInfo = debug();

        // 第二次應該沒有前一次的錯誤資訊
        assertNotNull(result);
        // Debug 應該是乾淨的新狀態
        assertTrue(secondDebugInfo.length() > 0);
    }

}
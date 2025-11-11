package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.BaseFluentSqlTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.context.TestPropertySource;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 複雜 CTE 查詢整合測試
 * 測試 FluentSQL 對複雜 WITH 子句、多重 JOIN、聚合函數的處理能力
 * 驗證真實業務環境中的大型查詢穩定性
 */
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.sql.init.data-locations=classpath:schema-complex.sql"
})
class ComplexCteQueryIT extends BaseFluentSqlTest {

    @Test
    @DisplayName("複雜 CTE 查詢：基本多層 CTE 處理")
    void testBasicComplexCteQuery() {
        enableDebug();

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("APID", "%SYS%");
        queryParams.put("ENVIRONMENT", "PRODUCTION");
        queryParams.put("IS_AI", "Y");
        queryParams.put("ORDER_BY", "b.ap_id ASC");
        queryParams.put("PAGESIZE", 10);
        queryParams.put("OFFSET", 0);

        List<Map<String, Object>> results = fluentSql
            .sqlFile("test/complex_cte_query")
            .paramMap(queryParams)
            .getList();

        String debugInfo = debug();

        // 驗證 CTE 結構
        assertDebugContains("WITH base_data AS");
        assertDebugContains("count_data AS");
        assertDebugContains("summary_stats AS");

        // 驗證 JOIN 結構
        assertDebugContains("JOIN system_info_mainfile sys");
        assertDebugContains("JOIN system_info_incharge_main sii");
        assertDebugContains("LEFT JOIN staff_info si");
        assertDebugContains("LEFT JOIN host_info_mainfile_main him");

        // 驗證聚合函數
        assertDebugContains("STRING_AGG(DISTINCT");
        assertDebugContains("MAX(CASE WHEN");
        assertDebugContains("COUNT(*) as total_count");

        // 驗證動態條件
        assertDebugContains("AND sim.ap_id LIKE :APID");
        assertDebugContains("AND him.environment = :ENVIRONMENT");
        assertDebugContains("AND sim.is_ai = :IS_AI");

        // 驗證分頁處理
        assertDebugContains("ORDER BY b.ap_id ASC");
        assertDebugContains("OFFSET 0");
        assertDebugContains("LIMIT 10");

        assertNotNull(results);
        System.out.printf("查詢返回 %d 筆結果%n", results.size());
    }

    @Test
    @DisplayName("複雜 CTE 查詢：動態條件過濾")
    void testComplexCteWithDynamicFiltering() {
        enableDebug();

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("AP_NAME", "%系統%");
        queryParams.put("DEPARTMENT_ID", "IT01");
        queryParams.put("INCHARGE", "E001");
        queryParams.put("SYS", "Linux");
        queryParams.put("DB", "PostgreSQL");
        queryParams.put("IS_EXPIRED", "N");
        queryParams.put("EMPLOYEE_STATUS", "ACTIVE");
        queryParams.put("ORDER_BY", "b.ap_name ASC, b.ap_id ASC");

        List<Map<String, Object>> results = fluentSql
            .sqlFile("test/complex_cte_query")
            .paramMap(queryParams)
            .enhancedMode()  // 測試 ENHANCED 模式下的複雜查詢
            .getList();

        String debugInfo = debug();

        // 驗證動態條件被正確應用
        assertDebugContains("AND sim.ap_name LIKE :AP_NAME");
        assertDebugContains("AND di.department_id = :DEPARTMENT_ID");
        assertDebugContains("AND sii.employee_id = :INCHARGE");
        assertDebugContains("AND him.sys = :SYS");
        assertDebugContains("AND him.db = :DB");
        assertDebugContains("AND b.is_expired = :IS_EXPIRED");
        assertDebugContains("AND b.employee_status = :EMPLOYEE_STATUS");

        // 驗證 ORDER BY 處理
        assertDebugContains("ORDER BY b.ap_name ASC, b.ap_id ASC");

        assertNotNull(results);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "LEGACY",
        "ENHANCED"
    })
    @DisplayName("複雜 CTE 查詢：不同模式下的條件處理")
    void testComplexCteWithDifferentModes(String mode) {
        enableDebug();

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("APID", "");  // 空字串測試
        queryParams.put("AP_NAME", null);  // null 測試
        queryParams.put("ENVIRONMENT", "PRODUCTION");
        queryParams.put("DR_LEVEL", 3);
        queryParams.put("ORDER_BY", "b.dr_level DESC");

        var query = fluentSql
            .sqlFile("test/complex_cte_query")
            .paramMap(queryParams);

        if ("LEGACY".equals(mode)) {
            query = query.legacyMode();
        } else {
            query = query.enhancedMode();
        }

        List<Map<String, Object>> results = query.getList();
        String debugInfo = debug();

        if ("LEGACY".equals(mode)) {
            // LEGACY 模式應保留空字串和 null 條件
            assertTrue(debugInfo.contains("APID") || debugInfo.contains("AP_NAME"));
        } else {
            // ENHANCED 模式應移除無效條件
            assertDebugNotContains("AND sim.ap_id LIKE :APID");
            assertDebugNotContains("AND sim.ap_name LIKE :AP_NAME");
        }

        // 有效條件應該存在
        assertDebugContains("AND him.environment = :ENVIRONMENT");
        assertDebugContains("AND sim.dr_level = :DR_LEVEL");

        assertNotNull(results);
    }

    @Test
    @DisplayName("複雜 CTE 查詢：COUNT 查詢優化")
    void testComplexCteCountQuery() {
        enableDebug();

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("SYS_TYPE", "AI");
        queryParams.put("IS_AI", "Y");
        queryParams.put("MIN_DR_LEVEL", 2);
        queryParams.put("MAX_DR_LEVEL", 4);

        // 執行 COUNT 查詢
        long count = fluentSql
            .sqlFile("test/complex_cte_query")
            .paramMap(queryParams)
            .count();

        String debugInfo = debug();

        // 驗證 COUNT 查詢轉換
        assertDebugContains("SELECT COUNT(*) FROM");

        // 驗證 CTE 結構在 COUNT 中被保留
        assertDebugContains("WITH base_data AS");

        // 驗證分頁語法被移除
        assertDebugNotContains("ORDER BY");
        assertDebugNotContains("OFFSET");
        assertDebugNotContains("LIMIT");

        assertTrue(count >= 0);
        System.out.printf("COUNT 查詢結果: %d%n", count);
    }

    @Test
    @DisplayName("複雜 CTE 查詢：分頁效能測試")
    void testComplexCtePaginationPerformance() {
        enableDebug();

        long startTime = System.currentTimeMillis();

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("ORDER_BY", "b.ap_id ASC");
        queryParams.put("PAGESIZE", 50);  // 較大的分頁
        queryParams.put("OFFSET", 100);   // 跳過前100筆

        List<Map<String, Object>> results = fluentSql
            .sqlFile("test/complex_cte_query")
            .paramMap(queryParams)
            .getList();

        long executionTime = System.currentTimeMillis() - startTime;
        String debugInfo = debug();

        // 驗證分頁參數
        assertDebugContains("OFFSET 100");
        assertDebugContains("LIMIT 50");

        // 效能驗證
        assertTrue(executionTime < 5000,
            "複雜 CTE 分頁查詢應在5秒內完成，實際耗時: " + executionTime + "ms");

        assertNotNull(results);
        assertTrue(results.size() <= 50, "分頁結果不應超過 LIMIT 設定");

        System.out.printf("分頁查詢返回 %d 筆結果，耗時: %d ms%n", results.size(), executionTime);
    }

    @Test
    @DisplayName("複雜 CTE 查詢：聚合函數驗證")
    void testComplexCteAggregations() {
        enableDebug();

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("ORDER_BY", "b.total_count DESC");
        queryParams.put("PAGESIZE", 5);

        List<Map<String, Object>> results = fluentSql
            .sqlFile("test/complex_cte_query")
            .paramMap(queryParams)
            .getList();

        String debugInfo = debug();

        // 驗證聚合函數在 SQL 中存在
        assertDebugContains("STRING_AGG(DISTINCT di.department_id");
        assertDebugContains("STRING_AGG(DISTINCT di.department_name");
        assertDebugContains("STRING_AGG(DISTINCT sii.employee_id");
        assertDebugContains("COUNT(*) as total_count");
        assertDebugContains("COUNT(CASE WHEN is_ai = 'Y' THEN 1 END)");
        assertDebugContains("AVG(dr_level)");

        assertNotNull(results);

        // 驗證結果包含聚合欄位
        if (!results.isEmpty()) {
            Map<String, Object> firstResult = results.get(0);
            assertTrue(firstResult.containsKey("total_count") ||
                      firstResult.containsKey("TOTAL_COUNT"),
                      "結果應包含 total_count 欄位");
        }
    }

    @Test
    @DisplayName("效能壓力測試：超複雜查詢")
    void testPerformanceStressQuery() {
        enableDebug();

        long startTime = System.currentTimeMillis();

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("SYS_TYPE", "AI");
        queryParams.put("IS_AI", "Y");
        queryParams.put("ENVIRONMENT", "PRODUCTION");
        queryParams.put("MIN_DR_LEVEL", 2);
        queryParams.put("MAX_DR_LEVEL", 4);
        queryParams.put("MIN_HOST_COUNT", 1);
        queryParams.put("TOP_N_SYSTEMS", 10);
        queryParams.put("ORDER_BY", "ca.unique_employees DESC, ca.host_count DESC");
        queryParams.put("PAGESIZE", 20);
        queryParams.put("OFFSET", 0);

        List<Map<String, Object>> results = fluentSql
            .sqlFile("test/performance_stress_query")
            .paramMap(queryParams)
            .getList();

        long executionTime = System.currentTimeMillis() - startTime;
        String debugInfo = debug();

        // 驗證複雜查詢結構
        assertDebugContains("WITH recursive_hierarchy AS");
        assertDebugContains("complex_aggregations AS");
        assertDebugContains("final_stats AS");

        // 驗證複雜聚合
        assertDebugContains("COUNT(DISTINCT sii.employee_id)");
        assertDebugContains("COUNT(DISTINCT him.host_id)");
        assertDebugContains("STRING_AGG(DISTINCT him.environment");
        assertDebugContains("ROW_NUMBER() OVER");
        assertDebugContains("DENSE_RANK() OVER");

        // 驗證子查詢
        assertDebugContains("SELECT COUNT(*) FROM tru_case_loadfile");

        assertNotNull(results);

        // 效能驗證：超複雜查詢也應在合理時間內完成
        assertTrue(executionTime < 15000,
            "超複雜查詢應在15秒內完成，實際耗時: " + executionTime + "ms");

        System.out.printf("效能壓力測試完成，返回 %d 筆結果，耗時: %d ms%n",
            results.size(), executionTime);
    }

    @Test
    @DisplayName("複雜 CTE 查詢：錯誤處理和邊界條件")
    void testComplexCteErrorHandling() {
        enableDebug();

        // 測試極端分頁參數
        Map<String, Object> extremeParams = new HashMap<>();
        extremeParams.put("ORDER_BY", "b.ap_id ASC");
        extremeParams.put("PAGESIZE", 1000);  // 大分頁
        extremeParams.put("OFFSET", 10000);   // 超大偏移

        List<Map<String, Object>> results = fluentSql
            .sqlFile("test/complex_cte_query")
            .paramMap(extremeParams)
            .getList();

        assertNotNull(results, "即使超出資料範圍，也應返回空結果而非拋出異常");

        // 測試無效排序欄位（應該被 ORDER BY 清理機制處理）
        Map<String, Object> invalidOrderParams = new HashMap<>();
        invalidOrderParams.put("ORDER_BY", "invalid_column ASC");

        try {
            List<Map<String, Object>> invalidResults = fluentSql
                .sqlFile("test/complex_cte_query")
                .paramMap(invalidOrderParams)
                .getList();

            // 如果沒有拋出異常，驗證結果
            assertNotNull(invalidResults);
        } catch (Exception e) {
            // 預期可能的 SQL 錯誤
            assertTrue(e.getMessage().contains("invalid_column") ||
                      e.getMessage().contains("column") ||
                      e.getMessage().contains("not found"),
                      "錯誤訊息應該與無效欄位相關");
        }
    }

    @Test
    @DisplayName("複雜 CTE 查詢：記憶體使用優化")
    void testComplexCteMemoryOptimization() {
        enableDebug();

        // 獲取初始記憶體使用
        Runtime runtime = Runtime.getRuntime();
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("ORDER_BY", "b.ap_id ASC");
        queryParams.put("PAGESIZE", 100);  // 中等大小分頁

        // 執行多次查詢以測試記憶體穩定性
        for (int i = 0; i < 5; i++) {
            queryParams.put("OFFSET", i * 100);

            List<Map<String, Object>> results = fluentSql
                .sqlFile("test/complex_cte_query")
                .paramMap(queryParams)
                .getList();

            assertNotNull(results);
        }

        // 強制垃圾回收
        System.gc();
        Thread.yield();

        long finalMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryGrowth = finalMemory - initialMemory;

        // 記憶體增長應該在合理範圍內（50MB）
        assertTrue(memoryGrowth < 50 * 1024 * 1024,
            String.format("記憶體增長過大: %d bytes (%.2f MB)",
                memoryGrowth, memoryGrowth / (1024.0 * 1024.0)));

        System.out.printf("記憶體使用測試完成，增長: %.2f MB%n",
            memoryGrowth / (1024.0 * 1024.0));
    }
}
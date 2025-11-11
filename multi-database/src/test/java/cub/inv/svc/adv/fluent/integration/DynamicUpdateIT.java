package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.BaseFluentSqlTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.transaction.annotation.Transactional;

/**
 * 動態 UPDATE 語法整合測試
 * 測試真實業務中複雜的條件式更新需求
 * 驗證 FluentSQL 對動態 UPDATE 的處理能力
 */
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.sql.init.data-locations=classpath:schema-complex.sql"
})
@Transactional
class DynamicUpdateIT extends BaseFluentSqlTest {

    @BeforeEach
    void setUpComplexData() {
        // 額外的測試資料設置如果需要
    }

    @Test
    @DisplayName("動態 UPDATE：部分欄位更新")
    void testPartialFieldUpdate() {
        enableDebug();

        // 準備測試資料
        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("SET_LOAD_EMP_ID", "E999");  // 只更新這個欄位
        updateParams.put("WHERE_CASE_ID", 1L);        // 指定更新條件

        // 執行動態更新
        int updatedRows = fluentSql
            .sqlFile("test/dynamic_update")
            .paramMap(updateParams)
            .legacyMode()  // 測試 LEGACY 模式
            .execute();

        String debugInfo = debug();

        // 驗證更新結果
        assertTrue(updatedRows > 0, "應該有資料被更新");

        // 驗證 SQL 構建正確
        assertDebugContains("UPDATE tru_case_loadfile");
        assertDebugContains("load_emp_id = :SET_LOAD_EMP_ID");
        assertDebugContains("WHERE 1 = 1");
        assertDebugContains("AND case_id = :WHERE_CASE_ID");

        // 驗證未設置的參數條件被移除
        assertDebugNotContains("SET_COUNT");
        assertDebugNotContains("SET_ACT");
        assertDebugNotContains("WHERE_BILL_DATE");
    }

    @Test
    @DisplayName("動態 UPDATE：多欄位批量更新")
    void testMultipleFieldUpdate() {
        enableDebug();

        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("SET_LOAD_EMP_ID", "E888");
        updateParams.put("SET_COUNT", 999);
        updateParams.put("SET_ACT", "Y");
        updateParams.put("SET_SEND_DATE", LocalDate.of(2024, 12, 31));
        updateParams.put("SET_SEND_EMP_ID", "E777");

        // 批量更新條件：更新所有 2024年1月 的資料
        updateParams.put("WHERE_BILL_DATE", LocalDate.of(2024, 1, 15));

        int updatedRows = fluentSql
            .sqlFile("test/dynamic_update")
            .paramMap(updateParams)
            .enhancedMode()  // 測試 ENHANCED 模式
            .execute();

        String debugInfo = debug();

        // 驗證多欄位更新
        assertDebugContains("load_emp_id = :SET_LOAD_EMP_ID");
        assertDebugContains("count_value = :SET_COUNT");
        assertDebugContains("act = :SET_ACT");
        assertDebugContains("send_date = :SET_SEND_DATE");
        assertDebugContains("send_emp_id = :SET_SEND_EMP_ID");

        assertTrue(updatedRows >= 0);
    }

    @ParameterizedTest
    @CsvSource({
        "LEGACY, '', true",     // LEGACY 模式保留空字串條件
        "LEGACY, , true",       // LEGACY 模式保留 null 條件
        "ENHANCED, '', false",  // ENHANCED 模式移除空字串條件
        "ENHANCED, , false"     // ENHANCED 模式移除 null 條件
    })
    @DisplayName("動態 UPDATE：不同模式下的條件處理")
    void testUpdateWithDifferentModes(String mode, String empId, boolean shouldIncludeCondition) {
        enableDebug();

        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("SET_ACT", "N");
        updateParams.put("WHERE_LOAD_EMP_ID", empId);  // 空字串或 null

        var query = fluentSql
            .sqlFile("test/dynamic_update")
            .paramMap(updateParams);

        if ("LEGACY".equals(mode)) {
            query = query.legacyMode();
        } else {
            query = query.enhancedMode();
        }

        int result = query.execute();

        String debugInfo = debug();

        if (shouldIncludeCondition) {
            assertDebugContains("AND load_emp_id = :WHERE_LOAD_EMP_ID");
        } else {
            assertDebugNotContains("WHERE_LOAD_EMP_ID");
        }

        assertTrue(result >= 0);
    }

    @Test
    @DisplayName("動態 UPDATE：NULL 條件特殊處理")
    void testUpdateWithNullConditions() {
        enableDebug();

        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("SET_ACT", "Y");
        updateParams.put("WHERE_ACT_NULL", "Y");  // 特殊條件：act IS NULL

        int updatedRows = fluentSql
            .sqlFile("test/dynamic_update")
            .paramMap(updateParams)
            .execute();

        String debugInfo = debug();

        // 驗證特殊 NULL 條件處理
        assertDebugContains("'Y' = :WHERE_ACT_NULL AND act IS NULL");

        assertTrue(updatedRows >= 0);
    }

    @Test
    @DisplayName("動態 UPDATE：複雜條件組合")
    void testUpdateWithComplexConditions() {
        enableDebug();

        Map<String, Object> updateParams = new HashMap<>();
        // SET 欄位
        updateParams.put("SET_LOAD_EMP_ID", "E123");
        updateParams.put("SET_COUNT", 500);

        // WHERE 條件組合
        updateParams.put("WHERE_BILL_DATE", LocalDate.of(2024, 1, 15));
        updateParams.put("WHERE_BILL_TYPE", "A001");
        updateParams.put("WHERE_LOAD_DATE", LocalDate.of(2024, 1, 16));
        updateParams.put("WHERE_ACT_NULL", "Y");  // act IS NULL 條件

        int updatedRows = fluentSql
            .sqlFile("test/dynamic_update")
            .paramMap(updateParams)
            .execute();

        String debugInfo = debug();

        // 驗證複雜條件都被正確處理
        assertDebugContains("SET load_emp_id = :SET_LOAD_EMP_ID");
        assertDebugContains("SET count_value = :SET_COUNT");
        assertDebugContains("AND bill_date = :WHERE_BILL_DATE");
        assertDebugContains("AND bill_type = :WHERE_BILL_TYPE");
        assertDebugContains("AND load_date = :WHERE_LOAD_DATE");
        assertDebugContains("AND 'Y' = :WHERE_ACT_NULL AND act IS NULL");

        assertTrue(updatedRows >= 0);
    }

    @Test
    @DisplayName("動態 NULL 檢查查詢測試")
    void testDynamicNullCheckQuery() {
        enableDebug();

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("START_DATE", LocalDate.of(2024, 1, 1));
        queryParams.put("END_DATE", LocalDate.of(2024, 12, 31));
        queryParams.put("BILL_TYPES", Arrays.asList("A001", "A002", "B001"));
        queryParams.put("CHECK_NULL_ACT", "Y");           // 檢查 act IS NULL
        queryParams.put("CHECK_NOT_NULL_SEND_DATE", "Y"); // 檢查 send_date IS NOT NULL
        queryParams.put("ORDER_BY", "bill_date DESC, case_id ASC");

        List<Map<String, Object>> results = fluentSql
            .sqlFile("test/dynamic_null_check")
            .paramMap(queryParams)
            .getList();

        String debugInfo = debug();

        // 驗證 NULL 檢查條件
        assertDebugContains("AND bill_date >= :START_DATE");
        assertDebugContains("AND bill_date <= :END_DATE");
        assertDebugContains("AND bill_type IN (:BILL_TYPES)");
        assertDebugContains("AND 'Y' = :CHECK_NULL_ACT AND act IS NULL");
        assertDebugContains("AND 'Y' = :CHECK_NOT_NULL_SEND_DATE AND send_date IS NOT NULL");

        // 驗證未設置的條件被移除
        assertDebugNotContains("CHECK_NULL_SEND_DATE");
        assertDebugNotContains("LOAD_EMP_ID");

        assertNotNull(results);
    }

    @Test
    @DisplayName("UPDATE 效能測試：大批量更新")
    void testBulkUpdatePerformance() {
        enableDebug();

        long startTime = System.currentTimeMillis();

        Map<String, Object> bulkUpdateParams = new HashMap<>();
        bulkUpdateParams.put("SET_ACT", "BATCH_PROCESSED");
        // 不設置 WHERE 條件，更新所有記錄

        int updatedRows = fluentSql
            .sqlFile("test/dynamic_update")
            .paramMap(bulkUpdateParams)
            .execute();

        long executionTime = System.currentTimeMillis() - startTime;

        String debugInfo = debug();

        // 驗證批量更新
        assertDebugContains("UPDATE tru_case_loadfile");
        assertDebugContains("act = :SET_ACT");
        assertDebugContains("WHERE 1 = 1");  // 只有基本 WHERE

        // 效能驗證：大批量更新應該在合理時間內完成
        assertTrue(executionTime < 10000, "批量更新應在10秒內完成，實際耗時: " + executionTime + "ms");
        assertTrue(updatedRows > 0, "應該有記錄被更新");

        System.out.printf("批量更新 %d 筆記錄，耗時: %d ms%n", updatedRows, executionTime);
    }

    @Test
    @DisplayName("UPDATE 錯誤處理：參數驗證")
    void testUpdateErrorHandling() {
        enableDebug();

        // 測試空參數
        Map<String, Object> emptyParams = new HashMap<>();

        int result = fluentSql
            .sqlFile("test/dynamic_update")
            .paramMap(emptyParams)
            .execute();

        String debugInfo = debug();

        // 空參數應該產生基本的 UPDATE 語句
        assertDebugContains("UPDATE tru_case_loadfile");
        assertDebugContains("WHERE 1 = 1");

        // 應該沒有動態條件
        assertDebugNotContains("SET_");
        assertDebugNotContains("WHERE_");

        assertEquals(0, result, "沒有設置任何欄位，應該沒有記錄被更新");
    }
}
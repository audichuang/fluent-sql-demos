package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.BaseFluentSqlTest;
import io.github.audichuang.fluentsql.autoconfigure.FluentConfig.ConditionMode;
import io.github.audichuang.fluentsql.entity.TestUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 動態 SQL 整合測試
 * 驗證 LEGACY 和 ENHANCED 模式的動態條件處理
 */
class DynamicSqlIT extends BaseFluentSqlTest {

    @Test
    @DisplayName("LEGACY 模式：空字串參數應保留條件")
    void testLegacyModeKeepsEmptyStringConditions() {
        enableDebug();

        Map<String, Object> params = new HashMap<>();
        params.put("name", "");  // 空字串
        params.put("minAge", null);  // null

        List<TestUser> users = fluentSql
                .sqlFile("test/dynamic_conditions")
                .paramMap(params)
                .legacyMode()  // 使用 LEGACY 模式
                .orderBy("user_id ASC")
                .as(TestUser.class)
                .getList();

        // LEGACY 模式應保留所有條件（包含空字串）
        assertDebugContains("[✓啟用] AND user_name LIKE :name");
        assertDebugContains("條件保留");

        // 驗證結果
        assertNotNull(users);
    }

    @Test
    @DisplayName("ENHANCED 模式：空字串和 null 參數應移除條件")
    void testEnhancedModeRemovesInvalidConditions() {
        enableDebug();

        Map<String, Object> params = new HashMap<>();
        params.put("name", "");  // 空字串 - 應移除
        params.put("minAge", 25);  // 有效值 - 應保留
        params.put("userIds", Arrays.asList());  // 空集合 - 應移除

        List<TestUser> users = fluentSql
                .sqlFile("test/dynamic_conditions")
                .paramMap(params)
                .enhancedMode()  // 使用 ENHANCED 模式
                .orderBy("user_id ASC")
                .as(TestUser.class)
                .getList();

        // ENHANCED 模式應移除無效條件
        assertDebugContains("[✗停用] AND user_name LIKE :name");
        assertDebugContains("ENHANCED: 參數 name 值無效");
        assertDebugContains("[✓啟用] AND age_years >= :minAge");
        assertDebugContains("[✗停用] AND user_id IN (:userIds)");

        // 驗證結果
        assertNotNull(users);
    }

    @ParameterizedTest
    @CsvSource({
        "LEGACY, '', true",     // 空字串在 LEGACY 模式保留
        "LEGACY, , true",        // null 在 LEGACY 模式保留
        "ENHANCED, '', false",   // 空字串在 ENHANCED 模式移除
        "ENHANCED, , false"      // null 在 ENHANCED 模式移除
    })
    @DisplayName("參數化測試：不同模式下的條件處理")
    void testDynamicConditionsByMode(String mode, String nameValue, boolean shouldInclude) {
        enableDebug();

        Map<String, Object> params = new HashMap<>();
        params.put("name", nameValue);

        var query = fluentSql
                .sqlFile("test/dynamic_conditions")
                .paramMap(params)
                .orderBy("user_id ASC");

        if ("LEGACY".equals(mode)) {
            query = query.legacyMode();
        } else {
            query = query.enhancedMode();
        }

        List<TestUser> users = query.as(TestUser.class).getList();

        String debugInfo = debug();
        if (shouldInclude) {
            assertTrue(debugInfo.contains("[✓啟用] AND user_name LIKE :name"),
                "條件應該被保留在 " + mode + " 模式");
        } else {
            assertTrue(debugInfo.contains("[✗停用] AND user_name LIKE :name"),
                "條件應該被移除在 " + mode + " 模式");
        }

        assertNotNull(users);
    }

    @Test
    @DisplayName("複雜動態條件：多個條件組合測試")
    void testComplexDynamicConditions() {
        enableDebug();

        Map<String, Object> params = new HashMap<>();
        params.put("name", "%John%");              // 有效 - 保留
        params.put("minAge", 20);                  // 有效 - 保留
        params.put("maxAge", null);                // null - 移除
        params.put("active", true);                // 有效 - 保留
        params.put("userIds", Arrays.asList(1L, 2L, 3L));  // 有效集合 - 保留

        List<TestUser> users = fluentSql
                .sqlFile("test/dynamic_conditions")
                .paramMap(params)
                .enhancedMode()
                .orderBy("user_id ASC")
                .as(TestUser.class)
                .getList();

        // 驗證條件狀態
        assertDebugContains("[✓啟用] AND user_name LIKE :name");
        assertDebugContains("[✓啟用] AND age_years >= :minAge");
        assertDebugContains("[✗停用] AND age_years <= :maxAge");
        assertDebugContains("[✓啟用] AND is_active = :active");
        assertDebugContains("[✓啟用] AND user_id IN (:userIds)");

        assertNotNull(users);
        assertTrue(users.size() <= 3);  // 最多 3 個使用者（根據 userIds）
    }

    @Test
    @DisplayName("PostgreSQL 類型轉換：::type 不應被誤判為參數")
    void testPostgreSQLTypeCasting() {
        enableDebug();

        Map<String, Object> params = new HashMap<>();
        params.put("searchTerm", "%John%");
        params.put("fromDate", "2023-01-01");
        params.put("limit", 10);
        params.put("offset", 0);

        List<Map<String, Object>> result = fluentSql
                .sqlFile("test/pagination_test")
                .paramMap(params)
                .getList();

        String debugInfo = debug();

        // 驗證 ::varchar 和 ::date 不被誤判為參數
        assertDebugNotContains("缺少的參數: [varchar]");
        assertDebugNotContains("缺少的參數: [date]");
        assertDebugNotContains("缺少的參數: [timestamp]");

        // 應該正確識別真正的參數
        assertTrue(debugInfo.contains("searchTerm") || debugInfo.contains("fromDate"));

        assertNotNull(result);
    }

}
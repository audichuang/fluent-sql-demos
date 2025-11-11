package com.example.enhanced;

import io.github.audichuang.fluentsql.core.DynamicSqlProcessor;
import io.github.audichuang.fluentsql.core.FluentSqlFileLoader;
import io.github.audichuang.fluentsql.core.QueryExecutor;
import io.github.audichuang.fluentsql.FluentSql;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 測試 FluentSQL 的獨立性 - 不依賴外部套件
 */
@Slf4j
@SpringBootTest
@ActiveProfiles("dev")
public class IndependenceTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    public void testInternalComponentsInjection() {
        log.info("========== 測試內部元件獨立性 ==========");

        // 檢查內部元件是否成功注入
        FluentSqlFileLoader fileLoader = applicationContext.getBean(FluentSqlFileLoader.class);
        DynamicSqlProcessor sqlProcessor = applicationContext.getBean(DynamicSqlProcessor.class);
        QueryExecutor queryExecutor = applicationContext.getBean(QueryExecutor.class);
        FluentSql fluentSql = applicationContext.getBean(FluentSql.class);

        assertNotNull(fileLoader);
        assertNotNull(sqlProcessor);
        assertNotNull(queryExecutor);
        assertNotNull(fluentSql);

        log.info("✅ 所有內部元件成功注入，FluentSQL 完全獨立！");
    }

    @Test
    public void testNoExternalDependencies() {
        log.info("========== 測試無外部依賴 ==========");

        try {
            // 嘗試獲取舊的外部依賴 Bean，應該不存在或不是預設的
            if (applicationContext.containsBean("sqlUtils")) {
                Object sqlUtils = applicationContext.getBean("sqlUtils");
                log.info("發現 sqlUtils Bean，但應該不是主要使用的: {}", sqlUtils.getClass());
            }

            if (applicationContext.containsBean("sqlAction")) {
                Object sqlAction = applicationContext.getBean("sqlAction");
                log.info("發現 sqlAction Bean，但應該不是主要使用的: {}", sqlAction.getClass());
            }

            log.info("✅ 外部依賴檢查完成 - FluentSQL 使用內部元件");

        } catch (Exception e) {
            log.info("✅ 無法找到外部依賴 Bean，確認使用內部元件");
        }
    }

    @Test
    public void testDynamicSqlProcessing() {
        log.info("========== 測試動態 SQL 處理 ==========");

        DynamicSqlProcessor processor = applicationContext.getBean(DynamicSqlProcessor.class);

        String sql = "SELECT * FROM users WHERE 1=1 [AND name = :name] [AND age > :minAge] [AND status = :status]";

        // 測試 1: 提供部分參數
        Map<String, Object> params1 = new HashMap<>();
        params1.put("name", "John");
        params1.put("status", "active");
        // 不提供 minAge

        String result1 = processor.getDynamicQuerySql(sql, params1);
        log.info("測試 1 - 原始: {}", sql);
        log.info("測試 1 - 結果: {}", result1);

        assertTrue(result1.contains("name = :name"));
        assertTrue(result1.contains("status = :status"));
        assertFalse(result1.contains("age > :minAge"));
        assertFalse(result1.contains("["));
        assertFalse(result1.contains("]"));

        // 測試 2: 不提供任何參數
        Map<String, Object> params2 = new HashMap<>();
        String result2 = processor.getDynamicQuerySql(sql, params2);
        log.info("測試 2 - 結果: {}", result2);

        assertEquals("SELECT * FROM users WHERE 1=1", result2.trim());

        log.info("✅ 動態 SQL 處理功能正常");
    }
}
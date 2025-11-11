package io.github.audichuang.fluentsql;

import io.github.audichuang.fluentsql.autoconfigure.FluentConfig;
import io.github.audichuang.fluentsql.debug.DebugContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

/**
 * FluentSQL 測試基底類別
 * 提供共用的測試設定和清理邏輯
 */
@SpringBootTest(classes = com.example.FluentSqlTestApplication.class)
@TestPropertySource(properties = {
    "logging.level.io.github.audichuang.fluentsql=DEBUG",
    "spring.jpa.show-sql=true",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "fluent.sql.instances.mysql-main.enabled=false",
    "fluent.sql.instances.mysql-main.primary=false",
    "fluent.sql.instances.postgresql-main.enabled=false",
    "fluent.sql.instances.postgresql-main.primary=false",
    "fluent.sql.instances.postgresql-ai.primary=true",
    "fluent.sql.instances.mssql.primary=false",
    "fluent.sql.instances.oracle.primary=false"
})
@Transactional
public abstract class BaseFluentSqlTest {

    @Autowired
    protected FluentSql fluentSql;

    @Autowired
    protected FluentConfig fluentConfig;

    @BeforeEach
    protected void setUp() {
        // 清理 Debug 狀態
        DebugContext.clear();

        // 設定測試預設值
        setupTestDefaults();
    }

    @AfterEach
    protected void tearDown() {
        // 確保 ThreadLocal 清理
        DebugContext.clear();
    }

    /**
     * 設定測試預設值
     */
    protected void setupTestDefaults() {
        // 子類別可以覆寫此方法來設定特定的測試環境
    }

    /**
     * 啟用 Debug 模式
     */
    protected void enableDebug() {
        DebugContext.enableDebug();
    }

    /**
     * 停用 Debug 模式
     */
    protected void disableDebug() {
        DebugContext.disableDebug();
    }

    /**
     * 取得格式化的 Debug 資訊
     */
    protected String debug() {
        if (!DebugContext.isDebugEnabled()) {
            return "";
        }
        var debugInfo = DebugContext.getLastBuiltDebugInfo();
        return debugInfo != null ? debugInfo.format() : "";
    }

    /**
     * 驗證 Debug 資訊是否包含預期內容
     */
    protected void assertDebugContains(String expectedContent) {
        String debugInfo = debug();
        if (!debugInfo.contains(expectedContent)) {
            throw new AssertionError(
                String.format("Debug資訊未包含預期內容: %s\n實際內容:\n%s",
                expectedContent, debugInfo)
            );
        }
    }

    /**
     * 驗證 Debug 資訊不包含特定內容
     */
    protected void assertDebugNotContains(String unexpectedContent) {
        String debugInfo = debug();
        if (debugInfo.contains(unexpectedContent)) {
            throw new AssertionError(
                String.format("Debug資訊不應包含: %s\n實際內容:\n%s",
                unexpectedContent, debugInfo)
            );
        }
    }
}
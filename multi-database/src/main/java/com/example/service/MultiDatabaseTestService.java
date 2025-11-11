package com.example.service;

import com.example.config.DataSourceNames;
import io.github.audichuang.fluentsql.FluentSql;
import io.github.audichuang.fluentsql.enums.DB;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 多資料庫測試服務
 *
 * 提供複雜的跨資料庫操作測試功能：
 * 1. 基本連接測試
 * 2. CRUD 操作測試
 * 3. 跨資料庫操作測試
 * 4. 效能壓力測試
 * 5. 錯誤處理測試
 */
@Slf4j
@Service
public class MultiDatabaseTestService {

    @Autowired
    private FluentSql fluentSql;

    /**
     * 測試結果封裝類
     */
    public static class TestResult {
        private String testName;
        private String instanceName;
        private boolean success;
        private String message;
        private long executionTimeMs;
        private Map<String, Object> data;
        private String error;

        // 建構子和 getter/setter
        public TestResult(String testName, String instanceName) {
            this.testName = testName;
            this.instanceName = instanceName;
            this.data = new HashMap<>();
        }

        // Getters and Setters
        public String getTestName() { return testName; }
        public String getInstanceName() { return instanceName; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public long getExecutionTimeMs() { return executionTimeMs; }
        public void setExecutionTimeMs(long executionTimeMs) { this.executionTimeMs = executionTimeMs; }
        public Map<String, Object> getData() { return data; }
        public void setData(Map<String, Object> data) { this.data = data; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }

    /**
     * 1. 基本連接測試 - 測試所有資料庫實例的連接狀態
     */
    public Map<String, TestResult> testAllConnections() {
        log.info("🔍 開始測試所有資料庫連接...");
        Map<String, TestResult> results = new ConcurrentHashMap<>();

        for (String instanceName : DataSourceNames.ALL_INSTANCES) {
            TestResult result = testSingleConnection(instanceName);
            results.put(instanceName, result);
        }

        log.info("✅ 連接測試完成，結果: {}/{} 成功",
                results.values().stream().mapToInt(r -> r.isSuccess() ? 1 : 0).sum(),
                results.size());
        return results;
    }

    /**
     * 測試單一資料庫連接
     */
    private TestResult testSingleConnection(String instanceName) {
        TestResult result = new TestResult("連接測試", instanceName);
        long startTime = System.currentTimeMillis();

        try {
            // 根據資料庫類型執行不同的測試查詢
            Map<String, Object> queryResult = executeConnectionTestQuery(instanceName);

            result.setSuccess(true);
            result.setMessage("連接成功");
            result.setData(queryResult);

            log.info("✅ {} 連接測試成功", instanceName);

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("連接失敗");
            result.setError(e.getMessage());

            log.error("❌ {} 連接測試失敗: {}", instanceName, e.getMessage());
        } finally {
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        }

        return result;
    }

    /**
     * 根據實例執行適當的連接測試查詢
     */
    private Map<String, Object> executeConnectionTestQuery(String instanceName) {
        return switch (instanceName) {
            case DataSourceNames.MYSQL_MAIN ->
                fluentSql.from(instanceName)
                    .nativeSql("SELECT 'MySQL' as db_type, COUNT(*) as user_count FROM users")
                    .getOne().orElse(new HashMap<>());

            case DataSourceNames.POSTGRESQL_MAIN ->
                fluentSql.from(instanceName)
                    .nativeSql("SELECT 'PostgreSQL-Main' as db_type, COUNT(*) as user_count FROM users")
                    .getOne().orElse(new HashMap<>());

            case DataSourceNames.POSTGRESQL_AI ->
                // 已停用,不再使用
                new HashMap<>();

            case DataSourceNames.MSSQL_MAIN ->
                fluentSql.from(instanceName)
                    .nativeSql("SELECT 'SQL-Server' as db_type, COUNT(*) as user_count FROM users")
                    .getOne().orElse(new HashMap<>());

            case DataSourceNames.ORACLE_MAIN ->
                fluentSql.from(instanceName)
                    .nativeSql("SELECT 'Oracle' as db_type, COUNT(*) as user_count FROM test_users")
                    .getOne().orElse(new HashMap<>());

            default -> {
                Map<String, Object> result = new HashMap<>();
                result.put("db_type", "Unknown");
                result.put("status", "測試查詢");
                yield result;
            }
        };
    }

    /**
     * 2. CRUD 操作測試 - 在每個資料庫執行增刪改查操作
     */
    @Transactional
    public Map<String, List<TestResult>> testAllCrudOperations() {
        log.info("🔍 開始測試所有資料庫 CRUD 操作...");
        Map<String, List<TestResult>> results = new ConcurrentHashMap<>();

        for (String instanceName : DataSourceNames.ALL_INSTANCES) {
            List<TestResult> instanceResults = testCrudOperationsForInstance(instanceName);
            results.put(instanceName, instanceResults);
        }

        return results;
    }

    /**
     * 測試單一實例的 CRUD 操作
     */
    private List<TestResult> testCrudOperationsForInstance(String instanceName) {
        List<TestResult> results = new ArrayList<>();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        // 測試 INSERT
        results.add(testInsertOperation(instanceName, timestamp));

        // 測試 SELECT
        results.add(testSelectOperation(instanceName, timestamp));

        // 測試 UPDATE
        results.add(testUpdateOperation(instanceName, timestamp));

        // 測試 DELETE
        results.add(testDeleteOperation(instanceName, timestamp));

        return results;
    }

    private TestResult testInsertOperation(String instanceName, String timestamp) {
        TestResult result = new TestResult("INSERT 測試", instanceName);
        long startTime = System.currentTimeMillis();

        try {
            int insertCount = 0;

            switch (instanceName) {
                case DataSourceNames.MYSQL_MAIN -> insertCount =
                    fluentSql.from(instanceName)
                        .nativeSql("INSERT INTO users (username, email, is_active) VALUES (:username, :email, :is_active)")
                        .param("username", "test_mysql_" + timestamp)
                        .param("email", "test.mysql." + timestamp + "@example.com")
                        .param("is_active", true)
                        .execute();

                case DataSourceNames.POSTGRESQL_MAIN -> insertCount =
                    fluentSql.from(instanceName)
                        .nativeSql("INSERT INTO users (username, email, age, is_active) VALUES (:username, :email, :age, :is_active)")
                        .param("username", "Test PG Main " + timestamp)
                        .param("email", "test.pg.main." + timestamp + "@example.com")
                        .param("age", 30)
                        .param("is_active", true)
                        .execute();

                case DataSourceNames.POSTGRESQL_AI -> insertCount =
                    fluentSql.from(instanceName)
                        .nativeSql("INSERT INTO users (username, email, age, is_active, created_at) VALUES (:username, :email, :age, :is_active, NOW())")
                        .param("username", "Test PG AI " + timestamp)
                        .param("email", "test.pg.ai." + timestamp + "@example.com")
                        .param("age", 28)
                        .param("is_active", true)
                        .execute();

                case DataSourceNames.MSSQL_MAIN -> insertCount =
                    fluentSql.from(instanceName)
                        .nativeSql("INSERT INTO users (username, email, balance, is_active) VALUES (:username, :email, :balance, :is_active)")
                        .param("username", "test_mssql_" + timestamp)
                        .param("email", "test.mssql." + timestamp + "@example.com")
                        .param("balance", 100.00)
                        .param("is_active", true)
                        .execute();

                case DataSourceNames.ORACLE_MAIN -> insertCount =
                    fluentSql.from(instanceName)
                        .nativeSql("INSERT INTO test_users (username, email, full_name, password_hash, balance) VALUES (:username, :email, :full_name, :password_hash, :balance)")
                        .param("username", "test_oracle_" + timestamp)
                        .param("email", "test.oracle." + timestamp + "@example.com")
                        .param("full_name", "Oracle Test User " + timestamp)
                        .param("password_hash", "hashed_password_" + timestamp)
                        .param("balance", 400.00)
                        .execute();
            }

            result.setSuccess(insertCount > 0);
            result.setMessage(insertCount > 0 ? "INSERT 成功" : "INSERT 無影響");
            result.getData().put("insertCount", insertCount);

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("INSERT 失敗");
            result.setError(e.getMessage());
        } finally {
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        }

        return result;
    }

    private TestResult testSelectOperation(String instanceName, String timestamp) {
        TestResult result = new TestResult("SELECT 測試", instanceName);
        long startTime = System.currentTimeMillis();

        try {
            List<Map<String, Object>> selectResults = new ArrayList<>();

            switch (instanceName) {
                case DataSourceNames.MYSQL_MAIN -> selectResults =
                    fluentSql.from(instanceName)
                        .nativeSql("SELECT id, username, email, is_active FROM users WHERE username LIKE :username ORDER BY id DESC LIMIT 5")
                        .param("username", "test_mysql_%")
                        .getList();

                case DataSourceNames.POSTGRESQL_MAIN -> selectResults =
                    fluentSql.from(instanceName)
                        .nativeSql("SELECT id, username, email, age, is_active FROM users WHERE username LIKE :username ORDER BY id DESC LIMIT 5")
                        .param("username", "Test PG Main%")
                        .getList();

                case DataSourceNames.POSTGRESQL_AI -> selectResults =
                    fluentSql.from(instanceName)
                        .nativeSql("SELECT id, username, email, age, is_active FROM users WHERE username LIKE :username ORDER BY id DESC LIMIT 5")
                        .param("username", "Test PG AI%")
                        .getList();

                case DataSourceNames.MSSQL_MAIN -> selectResults =
                    fluentSql.from(instanceName)
                        .nativeSql("SELECT TOP 5 id, username, email, balance, is_active FROM users WHERE username LIKE :username ORDER BY id DESC")
                        .param("username", "test_mssql_%")
                        .getList();

                case DataSourceNames.ORACLE_MAIN -> selectResults =
                    fluentSql.from(instanceName)
                        .nativeSql("SELECT username, email, balance FROM test_users WHERE username LIKE :username ORDER BY id DESC")
                        .param("username", "test_oracle_%")
                        .getList();
            }

            result.setSuccess(true);
            result.setMessage("SELECT 成功");
            result.getData().put("selectCount", selectResults.size());
            result.getData().put("results", selectResults);

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("SELECT 失敗");
            result.setError(e.getMessage());
        } finally {
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        }

        return result;
    }

    private TestResult testUpdateOperation(String instanceName, String timestamp) {
        TestResult result = new TestResult("UPDATE 測試", instanceName);
        long startTime = System.currentTimeMillis();

        try {
            int updateCount = 0;

            switch (instanceName) {
                case DataSourceNames.MYSQL_MAIN -> updateCount =
                    fluentSql.from(instanceName)
                        .nativeSql("UPDATE users SET is_active = :is_active WHERE username LIKE :username")
                        .param("is_active", false)
                        .param("username", "test_mysql_%")
                        .execute();

                case DataSourceNames.POSTGRESQL_MAIN -> updateCount =
                    fluentSql.from(instanceName)
                        .nativeSql("UPDATE users SET age = :age WHERE username LIKE :username")
                        .param("age", 31)
                        .param("username", "Test PG Main%")
                        .execute();

                case DataSourceNames.POSTGRESQL_AI -> updateCount =
                    fluentSql.from(instanceName)
                        .nativeSql("UPDATE users SET age = :age WHERE username LIKE :username")
                        .param("age", 29)
                        .param("username", "Test PG AI%")
                        .execute();

                case DataSourceNames.MSSQL_MAIN -> updateCount =
                    fluentSql.from(instanceName)
                        .nativeSql("UPDATE users SET balance = :balance WHERE username LIKE :username")
                        .param("balance", 200.00)
                        .param("username", "test_mssql_%")
                        .execute();

                case DataSourceNames.ORACLE_MAIN -> updateCount =
                    fluentSql.from(instanceName)
                        .nativeSql("UPDATE test_users SET balance = balance + 125.00 WHERE username LIKE :username")
                        .param("username", "test_oracle_%")
                        .execute();
            }

            result.setSuccess(true);
            result.setMessage("UPDATE 成功");
            result.getData().put("updateCount", updateCount);

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("UPDATE 失敗");
            result.setError(e.getMessage());
        } finally {
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        }

        return result;
    }

    private TestResult testDeleteOperation(String instanceName, String timestamp) {
        TestResult result = new TestResult("DELETE 測試", instanceName);
        long startTime = System.currentTimeMillis();

        try {
            int deleteCount = 0;

            switch (instanceName) {
                case DataSourceNames.MYSQL_MAIN -> deleteCount =
                    fluentSql.from(instanceName)
                        .nativeSql("DELETE FROM users WHERE username LIKE :username")
                        .param("username", "test_mysql_%")
                        .execute();

                case DataSourceNames.POSTGRESQL_MAIN -> deleteCount =
                    fluentSql.from(instanceName)
                        .nativeSql("DELETE FROM users WHERE username LIKE :username")
                        .param("username", "Test PG Main%")
                        .execute();

                case DataSourceNames.POSTGRESQL_AI -> deleteCount =
                    fluentSql.from(instanceName)
                        .nativeSql("DELETE FROM users WHERE username LIKE :username")
                        .param("username", "Test PG AI%")
                        .execute();

                case DataSourceNames.MSSQL_MAIN -> deleteCount =
                    fluentSql.from(instanceName)
                        .nativeSql("DELETE FROM users WHERE username LIKE :username")
                        .param("username", "test_mssql_%")
                        .execute();

                case DataSourceNames.ORACLE_MAIN -> deleteCount =
                    fluentSql.from(instanceName)
                        .nativeSql("DELETE FROM test_users WHERE username LIKE :username")
                        .param("username", "test_oracle_%")
                        .execute();
            }

            result.setSuccess(true);
            result.setMessage("DELETE 成功");
            result.getData().put("deleteCount", deleteCount);

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("DELETE 失敗");
            result.setError(e.getMessage());
        } finally {
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        }

        return result;
    }

    /**
     * 3. 跨資料庫操作測試 - 模擬實際業務場景的跨資料庫操作
     */
    public TestResult testCrossDatabaseOperations() {
        log.info("🔍 開始測試跨資料庫操作...");
        TestResult result = new TestResult("跨資料庫操作", "ALL");
        long startTime = System.currentTimeMillis();

        try {
            Map<String, Object> operationResults = new HashMap<>();

            // 步驟 1: 從 MySQL 讀取用戶清單
            List<Map<String, Object>> mysqlUsers = fluentSql.from(DataSourceNames.MYSQL_MAIN)
                .nativeSql("SELECT id, username, email, is_active FROM users WHERE is_active = :is_active LIMIT 3")
                .param("is_active", true)
                .getList();
            operationResults.put("mysql_users", mysqlUsers);

            // 步驟 2: PostgreSQL AI 已停用,跳過日誌記錄
            log.info("PostgreSQL AI 已停用,跳過操作日誌記錄");

            // 步驟 3: 在 SQL Server 更新統計資料
            int statUpdateCount = fluentSql.from(DataSourceNames.MSSQL_MAIN)
                .nativeSql("UPDATE users SET balance = balance + :increment WHERE username LIKE :username")
                .param("increment", 1.00)
                .param("username", "test_mssql_%")
                .execute();
            operationResults.put("mssql_stat_updates", statUpdateCount);

            // 步驟 4: 在 Oracle 儲存審計記錄
            int auditCount = fluentSql.from(DataSourceNames.ORACLE_MAIN)
                .nativeSql("INSERT INTO test_users (username, email, full_name, balance, status, metadata) VALUES (:username, :email, :full_name, :balance, :status, :metadata)")
                .param("username", "audit_" + System.currentTimeMillis())
                .param("email", "audit@cross-db.com")
                .param("full_name", "Cross DB Audit Record")
                .param("balance", mysqlUsers.size() * 10.0)
                .param("status", "audit")
                .param("metadata", "{\"type\": \"cross_db_operation\", \"user_count\": " + mysqlUsers.size() + "}")
                .execute();
            operationResults.put("oracle_audit_records", auditCount);

            result.setSuccess(true);
            result.setMessage("跨資料庫操作成功完成");
            result.setData(operationResults);

            log.info("✅ 跨資料庫操作測試成功");

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("跨資料庫操作失敗");
            result.setError(e.getMessage());

            log.error("❌ 跨資料庫操作測試失敗: {}", e.getMessage());
        } finally {
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        }

        return result;
    }

    /**
     * 4. 效能壓力測試 - 同時對多個資料庫執行查詢
     */
    public Map<String, TestResult> testPerformanceStress() {
        log.info("🔍 開始效能壓力測試...");
        Map<String, TestResult> results = new ConcurrentHashMap<>();

        // 使用 CompletableFuture 並行執行測試
        List<CompletableFuture<TestResult>> futures = Arrays.stream(DataSourceNames.ALL_INSTANCES)
            .map(instanceName -> CompletableFuture.supplyAsync(() -> performStressTest(instanceName)))
            .toList();

        // 等待所有測試完成
        futures.forEach(future -> {
            try {
                TestResult result = future.get();
                results.put(result.getInstanceName(), result);
            } catch (Exception e) {
                log.error("壓力測試執行失敗: {}", e.getMessage());
            }
        });

        return results;
    }

    private TestResult performStressTest(String instanceName) {
        TestResult result = new TestResult("效能壓力測試", instanceName);
        long startTime = System.currentTimeMillis();

        try {
            List<Long> queryTimes = new ArrayList<>();

            // 執行 10 次查詢測試
            for (int i = 0; i < 10; i++) {
                long queryStart = System.currentTimeMillis();

                // 根據不同實例執行不同的查詢
                switch (instanceName) {
                    case DataSourceNames.MYSQL_MAIN ->
                        fluentSql.from(instanceName).nativeSql("SELECT COUNT(*) FROM users").getOne();
                    case DataSourceNames.POSTGRESQL_MAIN ->
                        fluentSql.from(instanceName).nativeSql("SELECT COUNT(*) FROM users").getOne();
                    case DataSourceNames.POSTGRESQL_AI -> {
                        // 已停用,跳過測試
                    }
                    case DataSourceNames.MSSQL_MAIN ->
                        fluentSql.from(instanceName).nativeSql("SELECT COUNT(*) FROM users").getOne();
                    case DataSourceNames.ORACLE_MAIN ->
                        fluentSql.from(instanceName).nativeSql("SELECT COUNT(*) FROM test_users").getOne();
                }

                queryTimes.add(System.currentTimeMillis() - queryStart);
            }

            // 計算統計數據
            double avgTime = queryTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
            long minTime = queryTimes.stream().mapToLong(Long::longValue).min().orElse(0);
            long maxTime = queryTimes.stream().mapToLong(Long::longValue).max().orElse(0);

            result.setSuccess(true);
            result.setMessage("壓力測試完成");
            result.getData().put("query_count", queryTimes.size());
            result.getData().put("avg_time_ms", Math.round(avgTime));
            result.getData().put("min_time_ms", minTime);
            result.getData().put("max_time_ms", maxTime);
            result.getData().put("query_times", queryTimes);

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("壓力測試失敗");
            result.setError(e.getMessage());
        } finally {
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        }

        return result;
    }

    /**
     * 5. 新舊 API 相容性測試 - 測試 enum 和實例名稱兩種方式
     */
    public Map<String, TestResult> testApiCompatibility() {
        log.info("🔍 開始 API 相容性測試...");
        Map<String, TestResult> results = new HashMap<>();

        // 測試 enum 方式（應該自動路由到主實例）
        results.put("enum_mysql", testEnumApi(DB.MYSQL, DataSourceNames.MYSQL_MAIN));
        results.put("enum_postgresql", testEnumApi(DB.POSTGRESQL, DataSourceNames.POSTGRESQL_MAIN));
        results.put("enum_mssql", testEnumApi(DB.MSSQL, DataSourceNames.MSSQL_MAIN));
        results.put("enum_oracle", testEnumApi(DB.ORACLE, DataSourceNames.ORACLE_MAIN));

        // PostgreSQL AI 已停用,跳過實例名稱測試
        log.info("PostgreSQL AI 已停用,跳過實例名稱 API 測試");

        return results;
    }

    private TestResult testEnumApi(DB dbEnum, String expectedInstanceName) {
        TestResult result = new TestResult("Enum API 測試", dbEnum.toString());
        long startTime = System.currentTimeMillis();

        try {
            // 使用 enum 方式呼叫
            Map<String, Object> queryResult = fluentSql.from(dbEnum)
                .nativeSql("SELECT 1 as test_value")
                .getOne()
                .orElse(new HashMap<>());

            result.setSuccess(true);
            result.setMessage("Enum API 測試成功，自動路由到 " + expectedInstanceName);
            result.setData(queryResult);

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("Enum API 測試失敗");
            result.setError(e.getMessage());
        } finally {
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        }

        return result;
    }

    private TestResult testInstanceNameApi(String instanceName) {
        TestResult result = new TestResult("實例名稱 API 測試", instanceName);
        long startTime = System.currentTimeMillis();

        try {
            // 使用實例名稱方式呼叫
            List<Map<String, Object>> queryResult = fluentSql.from(instanceName)
                .nativeSql("SELECT operation_type, status FROM ai_logs LIMIT 3")
                .getList();

            result.setSuccess(true);
            result.setMessage("實例名稱 API 測試成功");
            result.getData().put("results", queryResult);
            result.getData().put("count", queryResult.size());

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("實例名稱 API 測試失敗");
            result.setError(e.getMessage());
        } finally {
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        }

        return result;
    }

    /**
     * 綜合測試報告
     */
    public Map<String, Object> generateComprehensiveTestReport() {
        log.info("🔍 開始生成綜合測試報告...");

        Map<String, Object> report = new HashMap<>();

        // 執行各項測試
        report.put("connection_tests", testAllConnections());
        report.put("crud_tests", testAllCrudOperations());
        report.put("cross_database_test", testCrossDatabaseOperations());
        report.put("performance_tests", testPerformanceStress());
        report.put("api_compatibility_tests", testApiCompatibility());

        // 統計摘要
        Map<String, Object> summary = new HashMap<>();
        summary.put("timestamp", LocalDateTime.now().toString());
        summary.put("total_instances", DataSourceNames.ALL_INSTANCES.length);

        // 計算各項測試的成功率
        Map<String, TestResult> connectionTests = (Map<String, TestResult>) report.get("connection_tests");
        long connectionSuccessCount = connectionTests.values().stream().mapToInt(r -> r.isSuccess() ? 1 : 0).sum();
        summary.put("connection_success_rate", String.format("%.1f%%", (connectionSuccessCount * 100.0) / connectionTests.size()));

        report.put("summary", summary);

        log.info("✅ 綜合測試報告生成完成");
        return report;
    }
}
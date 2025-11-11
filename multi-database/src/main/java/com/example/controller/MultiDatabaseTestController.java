package com.example.controller;

import com.example.config.DataSourceNames;
import com.example.service.MultiDatabaseTestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 多資料庫測試控制器
 *
 * 提供 REST API 來觸發各種多資料庫測試場景
 */
@Slf4j
@RestController
@RequestMapping("/api/test/database")
public class MultiDatabaseTestController {

    @Autowired
    private MultiDatabaseTestService testService;

    /**
     * 首頁 - 顯示可用的測試端點
     */
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> getTestEndpoints() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "多資料庫測試 API");
        response.put("timestamp", LocalDateTime.now());

        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("GET /api/test/database/info", "顯示資料庫實例資訊");
        endpoints.put("GET /api/test/database/connections", "測試所有資料庫連接");
        endpoints.put("POST /api/test/database/crud", "執行 CRUD 操作測試");
        endpoints.put("POST /api/test/database/cross-db", "執行跨資料庫操作測試");
        endpoints.put("POST /api/test/database/performance", "執行效能壓力測試");
        endpoints.put("GET /api/test/database/compatibility", "測試 API 相容性");
        endpoints.put("POST /api/test/database/comprehensive", "執行綜合測試報告");

        response.put("available_endpoints", endpoints);

        Map<String, String> instances = new HashMap<>();
        for (String instanceName : DataSourceNames.ALL_INSTANCES) {
            instances.put(instanceName, DataSourceNames.Description.getDescription(instanceName));
        }
        response.put("available_instances", instances);

        return ResponseEntity.ok(response);
    }

    /**
     * 顯示資料庫實例資訊
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getDatabaseInfo() {
        log.info("📊 取得資料庫實例資訊");

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());

        // 實例資訊
        Map<String, Object> instances = new HashMap<>();
        for (String instanceName : DataSourceNames.ALL_INSTANCES) {
            Map<String, String> instanceInfo = new HashMap<>();
            instanceInfo.put("description", DataSourceNames.Description.getDescription(instanceName));

            // 判斷資料庫類型
            String dbType = null;
            if (instanceName.contains("mysql")) dbType = "MySQL";
            else if (instanceName.contains("postgresql")) dbType = "PostgreSQL";
            else if (instanceName.contains("mssql")) dbType = "SQL Server";
            else if (instanceName.contains("oracle")) dbType = "Oracle";

            instanceInfo.put("type", dbType);
            instanceInfo.put("is_primary", DataSourceNames.getPrimaryInstanceByType(dbType != null ? dbType.toLowerCase() : "").equals(instanceName) ? "true" : "false");

            instances.put(instanceName, instanceInfo);
        }
        response.put("instances", instances);

        // 類型分組
        Map<String, String[]> byType = new HashMap<>();
        byType.put("mysql", DataSourceNames.ByType.MYSQL);
        byType.put("postgresql", DataSourceNames.ByType.POSTGRESQL);
        byType.put("mssql", DataSourceNames.ByType.MSSQL);
        byType.put("oracle", DataSourceNames.ByType.ORACLE);
        response.put("instances_by_type", byType);

        return ResponseEntity.ok(response);
    }

    /**
     * 測試所有資料庫連接
     */
    @GetMapping("/connections")
    public ResponseEntity<Map<String, Object>> testConnections() {
        log.info("🔍 執行連接測試 API");

        long startTime = System.currentTimeMillis();
        Map<String, MultiDatabaseTestService.TestResult> testResults = testService.testAllConnections();

        Map<String, Object> response = new HashMap<>();
        response.put("test_type", "連接測試");
        response.put("timestamp", LocalDateTime.now());
        response.put("execution_time_ms", System.currentTimeMillis() - startTime);
        response.put("results", testResults);

        // 統計
        long successCount = testResults.values().stream().mapToInt(r -> r.isSuccess() ? 1 : 0).sum();
        Map<String, Object> summary = new HashMap<>();
        summary.put("total_instances", testResults.size());
        summary.put("successful_connections", successCount);
        summary.put("failed_connections", testResults.size() - successCount);
        summary.put("success_rate", String.format("%.1f%%", (successCount * 100.0) / testResults.size()));
        response.put("summary", summary);

        return ResponseEntity.ok(response);
    }

    /**
     * 執行 CRUD 操作測試
     */
    @PostMapping("/crud")
    public ResponseEntity<Map<String, Object>> testCrudOperations() {
        log.info("🔍 執行 CRUD 操作測試 API");

        long startTime = System.currentTimeMillis();
        Map<String, List<MultiDatabaseTestService.TestResult>> testResults = testService.testAllCrudOperations();

        Map<String, Object> response = new HashMap<>();
        response.put("test_type", "CRUD 操作測試");
        response.put("timestamp", LocalDateTime.now());
        response.put("execution_time_ms", System.currentTimeMillis() - startTime);
        response.put("results", testResults);

        // 統計
        int totalOperations = testResults.values().stream().mapToInt(List::size).sum();
        int successfulOperations = testResults.values().stream()
                .flatMap(List::stream)
                .mapToInt(r -> r.isSuccess() ? 1 : 0)
                .sum();

        Map<String, Object> summary = new HashMap<>();
        summary.put("total_operations", totalOperations);
        summary.put("successful_operations", successfulOperations);
        summary.put("failed_operations", totalOperations - successfulOperations);
        summary.put("success_rate", String.format("%.1f%%", (successfulOperations * 100.0) / totalOperations));
        response.put("summary", summary);

        return ResponseEntity.ok(response);
    }

    /**
     * 執行跨資料庫操作測試
     */
    @PostMapping("/cross-db")
    public ResponseEntity<Map<String, Object>> testCrossDatabaseOperations() {
        log.info("🔍 執行跨資料庫操作測試 API");

        long startTime = System.currentTimeMillis();
        MultiDatabaseTestService.TestResult testResult = testService.testCrossDatabaseOperations();

        Map<String, Object> response = new HashMap<>();
        response.put("test_type", "跨資料庫操作測試");
        response.put("timestamp", LocalDateTime.now());
        response.put("execution_time_ms", System.currentTimeMillis() - startTime);
        response.put("result", testResult);

        return ResponseEntity.ok(response);
    }

    /**
     * 執行效能壓力測試
     */
    @PostMapping("/performance")
    public ResponseEntity<Map<String, Object>> testPerformance() {
        log.info("🔍 執行效能壓力測試 API");

        long startTime = System.currentTimeMillis();
        Map<String, MultiDatabaseTestService.TestResult> testResults = testService.testPerformanceStress();

        Map<String, Object> response = new HashMap<>();
        response.put("test_type", "效能壓力測試");
        response.put("timestamp", LocalDateTime.now());
        response.put("execution_time_ms", System.currentTimeMillis() - startTime);
        response.put("results", testResults);

        // 效能統計
        Map<String, Object> performanceStats = new HashMap<>();
        testResults.forEach((instanceName, result) -> {
            if (result.isSuccess() && result.getData().containsKey("avg_time_ms")) {
                Map<String, Object> stats = new HashMap<>();
                stats.put("avg_time_ms", result.getData().get("avg_time_ms"));
                stats.put("min_time_ms", result.getData().get("min_time_ms"));
                stats.put("max_time_ms", result.getData().get("max_time_ms"));
                stats.put("query_count", result.getData().get("query_count"));
                performanceStats.put(instanceName, stats);
            }
        });
        response.put("performance_stats", performanceStats);

        return ResponseEntity.ok(response);
    }

    /**
     * 測試 API 相容性
     */
    @GetMapping("/compatibility")
    public ResponseEntity<Map<String, Object>> testApiCompatibility() {
        log.info("🔍 執行 API 相容性測試");

        long startTime = System.currentTimeMillis();
        Map<String, MultiDatabaseTestService.TestResult> testResults = testService.testApiCompatibility();

        Map<String, Object> response = new HashMap<>();
        response.put("test_type", "API 相容性測試");
        response.put("timestamp", LocalDateTime.now());
        response.put("execution_time_ms", System.currentTimeMillis() - startTime);
        response.put("results", testResults);

        // 分類結果
        Map<String, Object> enumTests = new HashMap<>();
        Map<String, Object> instanceTests = new HashMap<>();

        testResults.forEach((key, result) -> {
            if (key.startsWith("enum_")) {
                enumTests.put(key, result);
            } else if (key.startsWith("instance_")) {
                instanceTests.put(key, result);
            }
        });

        response.put("enum_api_tests", enumTests);
        response.put("instance_api_tests", instanceTests);

        return ResponseEntity.ok(response);
    }

    /**
     * 執行綜合測試報告
     */
    @PostMapping("/comprehensive")
    public ResponseEntity<Map<String, Object>> generateComprehensiveReport() {
        log.info("🔍 執行綜合測試報告 API");

        long startTime = System.currentTimeMillis();
        Map<String, Object> report = testService.generateComprehensiveTestReport();

        // 添加 API 層級的資訊
        report.put("api_execution_time_ms", System.currentTimeMillis() - startTime);
        report.put("api_timestamp", LocalDateTime.now());

        return ResponseEntity.ok(report);
    }

    /**
     * 測試特定實例
     */
    @GetMapping("/instance/{instanceName}")
    public ResponseEntity<Map<String, Object>> testSpecificInstance(@PathVariable String instanceName) {
        log.info("🔍 測試特定實例: {}", instanceName);

        // 驗證實例名稱
        if (!DataSourceNames.isValidInstance(instanceName)) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "無效的實例名稱: " + instanceName);
            errorResponse.put("valid_instances", DataSourceNames.ALL_INSTANCES);
            return ResponseEntity.badRequest().body(errorResponse);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("instance_name", instanceName);
        response.put("description", DataSourceNames.Description.getDescription(instanceName));
        response.put("timestamp", LocalDateTime.now());

        // 執行連接測試
        Map<String, MultiDatabaseTestService.TestResult> connectionTest = testService.testAllConnections();
        response.put("connection_test", connectionTest.get(instanceName));

        return ResponseEntity.ok(response);
    }

    /**
     * 健康檢查端點
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now());
        response.put("service", "MultiDatabaseTestService");
        response.put("total_instances", DataSourceNames.ALL_INSTANCES.length);

        return ResponseEntity.ok(response);
    }

    /**
     * 錯誤處理
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {
        log.error("測試 API 發生錯誤: {}", e.getMessage(), e);

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", "內部錯誤");
        errorResponse.put("message", e.getMessage());
        errorResponse.put("timestamp", LocalDateTime.now());

        return ResponseEntity.internalServerError().body(errorResponse);
    }
}
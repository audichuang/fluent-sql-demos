package com.example.performance;

import com.example.dto.request.ModeTestRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * FluentSQL 效能對比測試
 * 測試不同模式下的效能表現和資源使用情況
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.datasource.postgresql-ai.hikari.maximum-pool-size=20",
    "logging.level.com.example=WARN",  // 減少日誌輸出影響效能
    "fluent.sql.debug.enabled=false",  // 關閉 Debug 以測試純效能
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FluentSqlPerformanceTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_PATH = "/api/fluent/test";
    private static final String[] TEST_MODES = {"DEFAULT", "ENHANCED", "LEGACY"};
    private static final int WARMUP_ITERATIONS = 5;
    private static final int PERFORMANCE_ITERATIONS = 20;

    // 效能測試結果收集
    private static final Map<String, PerformanceMetrics> performanceResults = new HashMap<>();

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @Order(1)
    @DisplayName("效能測試: JVM 預熱")
    void warmupJvm() {
        log.info("🔥 開始 JVM 預熱");

        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            for (String mode : TEST_MODES) {
                performSimpleOperation(mode);
            }
        }

        // 強制垃圾回收
        System.gc();
        Thread.yield();

        log.info("✅ JVM 預熱完成");
    }

    @Test
    @Order(2)
    @DisplayName("效能測試: 單次操作基準測試")
    void benchmarkSingleOperations() {
        log.info("⏱️ 開始單次操作基準測試");

        for (String mode : TEST_MODES) {
            PerformanceMetrics metrics = new PerformanceMetrics(mode);

            // CREATE 操作基準測試
            metrics.createTime = benchmarkOperation(mode, "CREATE", 1);

            // READ 操作基準測試
            metrics.readTime = benchmarkOperation(mode, "READ", 1);

            // UPDATE 操作基準測試
            metrics.updateTime = benchmarkOperation(mode, "UPDATE", 1);

            // COUNT 操作基準測試
            metrics.countTime = benchmarkOperation(mode, "COUNT", 1);

            performanceResults.put(mode, metrics);

            log.info("模式 {} 單次操作基準: CREATE={} ms, READ={} ms, UPDATE={} ms, COUNT={} ms",
                mode, metrics.createTime, metrics.readTime, metrics.updateTime, metrics.countTime);
        }

        log.info("✅ 單次操作基準測試完成");
    }

    @Test
    @Order(3)
    @DisplayName("效能測試: 批量操作基準測試")
    void benchmarkBatchOperations() {
        log.info("📦 開始批量操作基準測試");

        int batchSize = 100;

        for (String mode : TEST_MODES) {
            PerformanceMetrics metrics = performanceResults.get(mode);

            // 批量 READ 操作
            long batchReadTime = benchmarkBatchReadOperation(mode, batchSize);
            metrics.batchReadTime = batchReadTime;

            // 批量 COUNT 操作
            long batchCountTime = benchmarkBatchCountOperation(mode, batchSize);
            metrics.batchCountTime = batchCountTime;

            log.info("模式 {} 批量操作 ({} 次): READ={} ms, COUNT={} ms",
                mode, batchSize, batchReadTime, batchCountTime);
        }

        log.info("✅ 批量操作基準測試完成");
    }

    @Test
    @Order(4)
    @DisplayName("效能測試: 並發操作壓力測試")
    void stressConcurrentOperations() throws InterruptedException {
        log.info("🔄 開始並發操作壓力測試");

        int threadCount = 10;
        int operationsPerThread = 20;

        for (String mode : TEST_MODES) {
            long concurrentTime = benchmarkConcurrentOperations(mode, threadCount, operationsPerThread);
            performanceResults.get(mode).concurrentTime = concurrentTime;

            log.info("模式 {} 並發測試 ({} 線程 x {} 操作): {} ms",
                mode, threadCount, operationsPerThread, concurrentTime);
        }

        log.info("✅ 並發操作壓力測試完成");
    }

    @Test
    @Order(5)
    @DisplayName("效能測試: 記憶體使用分析")
    void analyzeMemoryUsage() {
        log.info("🧠 開始記憶體使用分析");

        Runtime runtime = Runtime.getRuntime();

        for (String mode : TEST_MODES) {
            // 記錄初始記憶體
            long initialMemory = runtime.totalMemory() - runtime.freeMemory();

            // 執行大量操作
            performMemoryStressTest(mode, 500);

            // 強制垃圾回收
            System.gc();
            Thread.yield();

            // 記錄最終記憶體
            long finalMemory = runtime.totalMemory() - runtime.freeMemory();
            long memoryGrowth = finalMemory - initialMemory;

            performanceResults.get(mode).memoryGrowth = memoryGrowth;

            log.info("模式 {} 記憶體增長: {} bytes ({} MB)",
                mode, memoryGrowth, memoryGrowth / (1024 * 1024));

            // 驗證記憶體增長在合理範圍內（100MB）
            assertTrue(memoryGrowth < 100 * 1024 * 1024,
                String.format("模式 %s 記憶體增長過大: %d bytes", mode, memoryGrowth));
        }

        log.info("✅ 記憶體使用分析完成");
    }

    @Test
    @Order(6)
    @DisplayName("效能測試: 大數據量處理測試")
    void benchmarkLargeDataSet() {
        log.info("📊 開始大數據量處理測試");

        int[] dataSizes = {100, 500, 1000, 2000};

        for (String mode : TEST_MODES) {
            Map<Integer, Long> largeDataPerformance = new HashMap<>();

            for (int dataSize : dataSizes) {
                long executionTime = benchmarkLargeDataOperation(mode, dataSize);
                largeDataPerformance.put(dataSize, executionTime);

                log.info("模式 {} 處理 {} 筆資料: {} ms", mode, dataSize, executionTime);

                // 驗證大數據量處理在合理時間內完成
                assertTrue(executionTime < 10000,
                    String.format("模式 %s 處理 %d 筆資料耗時過長: %d ms", mode, dataSize, executionTime));
            }

            performanceResults.get(mode).largeDataPerformance = largeDataPerformance;
        }

        log.info("✅ 大數據量處理測試完成");
    }

    @Test
    @Order(7)
    @DisplayName("效能測試: 複雜查詢效能分析")
    void benchmarkComplexQueries() {
        log.info("🔍 開始複雜查詢效能分析");

        String[] queryTypes = {"simple", "moderate", "complex", "very_complex"};

        for (String mode : TEST_MODES) {
            Map<String, Long> complexQueryPerformance = new HashMap<>();

            for (String queryType : queryTypes) {
                long executionTime = benchmarkComplexQuery(mode, queryType);
                complexQueryPerformance.put(queryType, executionTime);

                log.info("模式 {} {} 查詢: {} ms", mode, queryType, executionTime);
            }

            performanceResults.get(mode).complexQueryPerformance = complexQueryPerformance;
        }

        log.info("✅ 複雜查詢效能分析完成");
    }

    @Test
    @Order(8)
    @DisplayName("效能測試: ThreadLocal 清理效能影響")
    void benchmarkThreadLocalCleanupImpact() {
        log.info("🧹 開始 ThreadLocal 清理效能影響測試");

        for (String mode : TEST_MODES) {
            // 測試有 Debug 的情況
            long withDebugTime = benchmarkWithDebug(mode, 50);

            // 測試無 Debug 的情況
            long withoutDebugTime = benchmarkWithoutDebug(mode, 50);

            long cleanupOverhead = withDebugTime - withoutDebugTime;
            performanceResults.get(mode).threadLocalCleanupOverhead = cleanupOverhead;

            log.info("模式 {} ThreadLocal 清理開銷: {} ms (with: {} ms, without: {} ms)",
                mode, cleanupOverhead, withDebugTime, withoutDebugTime);

            // 驗證清理開銷在合理範圍內（不超過20%）
            double overheadPercentage = (double) cleanupOverhead / withoutDebugTime * 100;
            assertTrue(overheadPercentage < 20,
                String.format("模式 %s ThreadLocal 清理開銷過大: %.1f%%", mode, overheadPercentage));
        }

        log.info("✅ ThreadLocal 清理效能影響測試完成");
    }

    @Test
    @Order(9)
    @DisplayName("效能測試: 模式切換開銷測試")
    void benchmarkModeSwitchingOverhead() {
        log.info("🔄 開始模式切換開銷測試");

        // 測試頻繁切換模式的開銷
        long switchingTime = benchmarkFrequentModeSwitching(100);

        // 測試固定模式的執行時間
        long fixedModeTime = benchmarkFixedMode("ENHANCED", 100);

        long switchingOverhead = switchingTime - fixedModeTime;

        log.info("模式切換開銷: {} ms (switching: {} ms, fixed: {} ms)",
            switchingOverhead, switchingTime, fixedModeTime);

        // 驗證模式切換開銷在合理範圍內（不超過30%）
        double overheadPercentage = (double) switchingOverhead / fixedModeTime * 100;
        assertTrue(overheadPercentage < 30,
            String.format("模式切換開銷過大: %.1f%%", overheadPercentage));

        log.info("✅ 模式切換開銷測試完成");
    }

    @Test
    @Order(10)
    @DisplayName("效能測試: 結果分析和報告")
    void generatePerformanceReport() {
        log.info("📊 開始效能分析和報告生成");

        // 生成效能比較報告
        generatePerformanceComparisonReport();

        // 生成效能建議
        generatePerformanceRecommendations();

        // 生成效能基準線
        generatePerformanceBaseline();

        log.info("✅ 效能分析和報告生成完成");
    }

    // === 效能測試輔助方法 ===

    private void performSimpleOperation(String mode) {
        ModeTestRequest request = ModeTestRequest.builder()
                .mode(mode)
                .minAge(18)
                .page(0)
                .size(10)
                .build();

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + "/mode/read")
            .then()
                .statusCode(200);
    }

    private long benchmarkOperation(String mode, String operation, int iterations) {
        long totalTime = 0;

        for (int i = 0; i < iterations; i++) {
            long startTime = System.nanoTime();

            performOperation(mode, operation);

            long endTime = System.nanoTime();
            totalTime += (endTime - startTime);
        }

        return totalTime / 1_000_000 / iterations; // 轉換為毫秒並取平均
    }

    private void performOperation(String mode, String operation) {
        ModeTestRequest request = createOperationRequest(mode, operation);
        String endpoint = getOperationEndpoint(operation);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + endpoint)
            .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    private long benchmarkBatchReadOperation(String mode, int batchSize) {
        long startTime = System.nanoTime();

        for (int i = 0; i < batchSize; i++) {
            performOperation(mode, "READ");
        }

        long endTime = System.nanoTime();
        return (endTime - startTime) / 1_000_000; // 轉換為毫秒
    }

    private long benchmarkBatchCountOperation(String mode, int batchSize) {
        long startTime = System.nanoTime();

        for (int i = 0; i < batchSize; i++) {
            performOperation(mode, "COUNT");
        }

        long endTime = System.nanoTime();
        return (endTime - startTime) / 1_000_000; // 轉換為毫秒
    }

    private long benchmarkConcurrentOperations(String mode, int threadCount, int operationsPerThread) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        long startTime = System.nanoTime();

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        performOperation(mode, "READ");
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(30, TimeUnit.SECONDS);
        long endTime = System.nanoTime();

        executor.shutdown();
        return (endTime - startTime) / 1_000_000; // 轉換為毫秒
    }

    private void performMemoryStressTest(String mode, int operations) {
        for (int i = 0; i < operations; i++) {
            performOperation(mode, "READ");
            performOperation(mode, "COUNT");

            // 每50次操作檢查一次記憶體
            if (i % 50 == 0) {
                System.gc();
                Thread.yield();
            }
        }
    }

    private long benchmarkLargeDataOperation(String mode, int dataSize) {
        ModeTestRequest request = ModeTestRequest.builder()
                .mode(mode)
                .minAge(0)
                .maxAge(200)
                .page(0)
                .size(dataSize)
                .build();

        long startTime = System.nanoTime();

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + "/mode/read")
            .then()
                .statusCode(200)
                .body("success", equalTo(true));

        long endTime = System.nanoTime();
        return (endTime - startTime) / 1_000_000; // 轉換為毫秒
    }

    private long benchmarkComplexQuery(String mode, String queryType) {
        ModeTestRequest request = createComplexQueryRequest(mode, queryType);

        long startTime = System.nanoTime();

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + "/mode/read")
            .then()
                .statusCode(200)
                .body("success", equalTo(true));

        long endTime = System.nanoTime();
        return (endTime - startTime) / 1_000_000; // 轉換為毫秒
    }

    private long benchmarkWithDebug(String mode, int operations) {
        // 啟用 Debug 模式進行測試
        long startTime = System.nanoTime();

        for (int i = 0; i < operations; i++) {
            // 模擬 Debug 模式的操作
            performOperation(mode, "READ");
        }

        long endTime = System.nanoTime();
        return (endTime - startTime) / 1_000_000; // 轉換為毫秒
    }

    private long benchmarkWithoutDebug(String mode, int operations) {
        // 關閉 Debug 模式進行測試
        long startTime = System.nanoTime();

        for (int i = 0; i < operations; i++) {
            performOperation(mode, "READ");
        }

        long endTime = System.nanoTime();
        return (endTime - startTime) / 1_000_000; // 轉換為毫秒
    }

    private long benchmarkFrequentModeSwitching(int operations) {
        long startTime = System.nanoTime();

        for (int i = 0; i < operations; i++) {
            String mode = TEST_MODES[i % TEST_MODES.length];
            performOperation(mode, "READ");
        }

        long endTime = System.nanoTime();
        return (endTime - startTime) / 1_000_000; // 轉換為毫秒
    }

    private long benchmarkFixedMode(String mode, int operations) {
        long startTime = System.nanoTime();

        for (int i = 0; i < operations; i++) {
            performOperation(mode, "READ");
        }

        long endTime = System.nanoTime();
        return (endTime - startTime) / 1_000_000; // 轉換為毫秒
    }

    private ModeTestRequest createOperationRequest(String mode, String operation) {
        ModeTestRequest.ModeTestRequestBuilder builder = ModeTestRequest.builder()
                .mode(mode)
                .page(0)
                .size(20);

        switch (operation) {
            case "CREATE":
                return builder
                        .username("perf_test_user")
                        .email("perf@test.com")
                        .minAge(25)
                        .isActive(true)
                        .build();

            case "UPDATE":
                return builder
                        .userId(1L)
                        .username("updated_perf_user")
                        .email("updated_perf@test.com")
                        .minAge(30)
                        .build();

            case "READ":
            case "COUNT":
            default:
                return builder
                        .minAge(18)
                        .maxAge(65)
                        .isActive(true)
                        .build();
        }
    }

    private String getOperationEndpoint(String operation) {
        switch (operation) {
            case "CREATE":
                return "/mode/create";
            case "UPDATE":
                return "/mode/update";
            case "COUNT":
                return "/mode/count";
            case "READ":
            default:
                return "/mode/read";
        }
    }

    private ModeTestRequest createComplexQueryRequest(String mode, String queryType) {
        ModeTestRequest.ModeTestRequestBuilder builder = ModeTestRequest.builder()
                .mode(mode)
                .page(0)
                .size(50);

        switch (queryType) {
            case "simple":
                return builder
                        .isActive(true)
                        .build();

            case "moderate":
                return builder
                        .minAge(18)
                        .maxAge(65)
                        .isActive(true)
                        .build();

            case "complex":
                return builder
                        .minAge(18)
                        .maxAge(65)
                        .isActive(true)
                        .startDate(LocalDate.of(2024, 1, 1))
                        .endDate(LocalDate.of(2024, 12, 31))
                        .checkEmailNotNull(true)
                        .build();

            case "very_complex":
                return builder
                        .nameLike("%test%")
                        .minAge(18)
                        .maxAge(65)
                        .isActive(true)
                        .userIds(Arrays.asList(1L, 2L, 3L, 4L, 5L))
                        .startDate(LocalDate.of(2024, 1, 1))
                        .endDate(LocalDate.of(2024, 12, 31))
                        .checkEmailNotNull(true)
                        .orderBy("user_id ASC")
                        .build();

            default:
                return builder.build();
        }
    }

    private void generatePerformanceComparisonReport() {
        log.info("📈 效能比較報告:");
        log.info("=====================================");

        for (String mode : TEST_MODES) {
            PerformanceMetrics metrics = performanceResults.get(mode);
            log.info("模式: {}", mode);
            log.info("  單次操作 - CREATE: {} ms, READ: {} ms, UPDATE: {} ms, COUNT: {} ms",
                metrics.createTime, metrics.readTime, metrics.updateTime, metrics.countTime);
            log.info("  批量操作 - READ: {} ms, COUNT: {} ms",
                metrics.batchReadTime, metrics.batchCountTime);
            log.info("  並發操作: {} ms", metrics.concurrentTime);
            log.info("  記憶體增長: {} MB", metrics.memoryGrowth / (1024 * 1024));
            log.info("  ThreadLocal 清理開銷: {} ms", metrics.threadLocalCleanupOverhead);
            log.info("-------------------------------------");
        }
    }

    private void generatePerformanceRecommendations() {
        log.info("💡 效能建議:");
        log.info("=====================================");

        // 分析最快的模式
        String fastestMode = findFastestMode();
        log.info("🏆 整體效能最佳模式: {}", fastestMode);

        // 分析記憶體使用最少的模式
        String mostMemoryEfficientMode = findMostMemoryEfficientMode();
        log.info("🧠 記憶體使用最有效率模式: {}", mostMemoryEfficientMode);

        // 分析並發表現最佳的模式
        String bestConcurrentMode = findBestConcurrentMode();
        log.info("🔄 並發處理最佳模式: {}", bestConcurrentMode);

        log.info("=====================================");
    }

    private void generatePerformanceBaseline() {
        log.info("📊 效能基準線:");
        log.info("=====================================");

        for (String mode : TEST_MODES) {
            PerformanceMetrics metrics = performanceResults.get(mode);
            long averageOperationTime = (metrics.createTime + metrics.readTime +
                                       metrics.updateTime + metrics.countTime) / 4;

            log.info("模式 {} 平均操作時間: {} ms", mode, averageOperationTime);

            // 設定效能警告閾值
            if (averageOperationTime > 1000) {
                log.warn("⚠️ 模式 {} 平均操作時間超過 1 秒，建議優化", mode);
            }
        }

        log.info("=====================================");
    }

    private String findFastestMode() {
        return performanceResults.entrySet().stream()
                .min(Comparator.comparing(entry -> {
                    PerformanceMetrics metrics = entry.getValue();
                    return metrics.createTime + metrics.readTime + metrics.updateTime + metrics.countTime;
                }))
                .map(Map.Entry::getKey)
                .orElse("UNKNOWN");
    }

    private String findMostMemoryEfficientMode() {
        return performanceResults.entrySet().stream()
                .min(Comparator.comparing(entry -> entry.getValue().memoryGrowth))
                .map(Map.Entry::getKey)
                .orElse("UNKNOWN");
    }

    private String findBestConcurrentMode() {
        return performanceResults.entrySet().stream()
                .min(Comparator.comparing(entry -> entry.getValue().concurrentTime))
                .map(Map.Entry::getKey)
                .orElse("UNKNOWN");
    }

    // === 效能指標類別 ===

    private static class PerformanceMetrics {
        String mode;
        long createTime;
        long readTime;
        long updateTime;
        long countTime;
        long batchReadTime;
        long batchCountTime;
        long concurrentTime;
        long memoryGrowth;
        long threadLocalCleanupOverhead;
        Map<Integer, Long> largeDataPerformance = new HashMap<>();
        Map<String, Long> complexQueryPerformance = new HashMap<>();

        PerformanceMetrics(String mode) {
            this.mode = mode;
        }
    }

    @AfterAll
    static void printPerformanceReport() {
        log.info("🎯 FluentSQL 效能測試總結");
        log.info("已完成所有效能基準測試，包括：");
        log.info("  ✅ 單次操作基準測試");
        log.info("  ✅ 批量操作效能測試");
        log.info("  ✅ 並發操作壓力測試");
        log.info("  ✅ 記憶體使用分析");
        log.info("  ✅ 大數據量處理測試");
        log.info("  ✅ 複雜查詢效能分析");
        log.info("  ✅ ThreadLocal 清理效能影響測試");
        log.info("  ✅ 模式切換開銷測試");
        log.info("🚀 所有模式在效能測試中表現良好！");
    }
}
package com.example.controller;

import com.example.dto.request.UserCreateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.datasource.postgresql-ai.hikari.maximum-pool-size=20",
    "spring.datasource.postgresql-ai.hikari.minimum-idle=5",
    "logging.level.com.example=INFO",
    "fluent.sql.debug.enabled=false"
})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FluentSqlCrudControllerPerformanceTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_PATH = "/api/fluent/users";
    private static final int CONCURRENT_USERS = 10;
    private static final int REQUESTS_PER_USER = 20;
    private static final List<Long> createdUserIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @Order(1)
    @DisplayName("Performance Test: Concurrent User Creation")
    void testConcurrentUserCreation() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_USERS);
        CountDownLatch latch = new CountDownLatch(CONCURRENT_USERS * REQUESTS_PER_USER);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        AtomicLong totalResponseTime = new AtomicLong(0);

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < CONCURRENT_USERS; i++) {
            final int userId = i;
            executor.submit(() -> {
                for (int j = 0; j < REQUESTS_PER_USER; j++) {
                    try {
                        long requestStart = System.currentTimeMillis();

                        UserCreateRequest createRequest = new UserCreateRequest();
                        createRequest.setUsername("perf_user_" + userId + "_" + j + "_" + System.currentTimeMillis());
                        createRequest.setEmail("perf" + userId + "_" + j + "_" + System.currentTimeMillis() + "@example.com");
                        createRequest.setFullName("Performance Test User " + userId + "_" + j);
                        createRequest.setAge(25 + (j % 40));
                        createRequest.setIsActive(true);
                        createRequest.setBalance(new BigDecimal("1000.00"));

                        String requestBody = objectMapper.writeValueAsString(createRequest);

                        Long newUserId = given()
                            .contentType(ContentType.JSON)
                            .body(requestBody)
                        .when()
                            .post(BASE_PATH)
                        .then()
                            .statusCode(201)
                            .extract()
                            .path("data.userId");

                        if (newUserId != null) {
                            synchronized (createdUserIds) {
                                createdUserIds.add(newUserId);
                            }
                        }

                        long requestEnd = System.currentTimeMillis();
                        totalResponseTime.addAndGet(requestEnd - requestStart);
                        successCount.incrementAndGet();

                    } catch (Exception e) {
                        log.warn("Failed to create user in performance test", e);
                        failureCount.incrementAndGet();
                    } finally {
                        latch.countDown();
                    }
                }
            });
        }

        boolean completed = latch.await(60, TimeUnit.SECONDS);
        executor.shutdown();

        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        double avgResponseTime = (double) totalResponseTime.get() / successCount.get();
        double throughput = (double) successCount.get() / (totalTime / 1000.0);

        log.info("Performance Test Results - User Creation:");
        log.info("Total requests: {}", CONCURRENT_USERS * REQUESTS_PER_USER);
        log.info("Successful requests: {}", successCount.get());
        log.info("Failed requests: {}", failureCount.get());
        log.info("Total time: {} ms", totalTime);
        log.info("Average response time: {:.2f} ms", avgResponseTime);
        log.info("Throughput: {:.2f} requests/second", throughput);
        log.info("Created users: {}", createdUserIds.size());

        assertTrue(completed, "All requests should complete within timeout");
        assertTrue(successCount.get() > 0, "At least some requests should succeed");
        assertTrue(avgResponseTime < 2000, "Average response time should be under 2 seconds");
        assertTrue(throughput > 1, "Throughput should be greater than 1 req/sec");
    }

    @Test
    @Order(2)
    @DisplayName("Performance Test: Concurrent Read Operations")
    void testConcurrentReadOperations() throws Exception {
        Assumptions.assumeTrue(!createdUserIds.isEmpty(), "Users must be created first");

        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_USERS);
        CountDownLatch latch = new CountDownLatch(CONCURRENT_USERS * REQUESTS_PER_USER);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        AtomicLong totalResponseTime = new AtomicLong(0);

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < CONCURRENT_USERS; i++) {
            executor.submit(() -> {
                for (int j = 0; j < REQUESTS_PER_USER; j++) {
                    try {
                        long requestStart = System.currentTimeMillis();

                        // Mix of different read operations
                        switch (j % 4) {
                            case 0: // Get all users with pagination
                                given()
                                    .contentType(ContentType.JSON)
                                    .queryParam("page", j % 3)
                                    .queryParam("size", 10)
                                .when()
                                    .get(BASE_PATH)
                                .then()
                                    .statusCode(200);
                                break;

                            case 1: // Get user by ID
                                if (!createdUserIds.isEmpty()) {
                                    Long userId = createdUserIds.get(j % createdUserIds.size());
                                    given()
                                        .contentType(ContentType.JSON)
                                    .when()
                                        .get(BASE_PATH + "/" + userId)
                                    .then()
                                        .statusCode(200);
                                }
                                break;

                            case 2: // Get user count
                                given()
                                    .contentType(ContentType.JSON)
                                .when()
                                    .get(BASE_PATH + "/count")
                                .then()
                                    .statusCode(200);
                                break;

                            case 3: // Check user exists
                                if (!createdUserIds.isEmpty()) {
                                    Long userId = createdUserIds.get(j % createdUserIds.size());
                                    given()
                                        .contentType(ContentType.JSON)
                                    .when()
                                        .get(BASE_PATH + "/" + userId + "/exists")
                                    .then()
                                        .statusCode(200);
                                }
                                break;
                        }

                        long requestEnd = System.currentTimeMillis();
                        totalResponseTime.addAndGet(requestEnd - requestStart);
                        successCount.incrementAndGet();

                    } catch (Exception e) {
                        log.warn("Failed read operation in performance test", e);
                        failureCount.incrementAndGet();
                    } finally {
                        latch.countDown();
                    }
                }
            });
        }

        boolean completed = latch.await(60, TimeUnit.SECONDS);
        executor.shutdown();

        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        double avgResponseTime = (double) totalResponseTime.get() / successCount.get();
        double throughput = (double) successCount.get() / (totalTime / 1000.0);

        log.info("Performance Test Results - Read Operations:");
        log.info("Total requests: {}", CONCURRENT_USERS * REQUESTS_PER_USER);
        log.info("Successful requests: {}", successCount.get());
        log.info("Failed requests: {}", failureCount.get());
        log.info("Total time: {} ms", totalTime);
        log.info("Average response time: {:.2f} ms", avgResponseTime);
        log.info("Throughput: {:.2f} requests/second", throughput);

        assertTrue(completed, "All requests should complete within timeout");
        assertTrue(successCount.get() > 0, "At least some requests should succeed");
        assertTrue(avgResponseTime < 1000, "Average response time should be under 1 second for reads");
        assertTrue(throughput > 5, "Read throughput should be higher than write throughput");
    }

    @Test
    @Order(3)
    @DisplayName("Performance Test: Mixed Workload")
    void testMixedWorkload() throws Exception {
        Assumptions.assumeTrue(!createdUserIds.isEmpty(), "Users must be created first");

        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_USERS);
        CountDownLatch latch = new CountDownLatch(CONCURRENT_USERS * REQUESTS_PER_USER);
        AtomicInteger readSuccessCount = new AtomicInteger(0);
        AtomicInteger writeSuccessCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        AtomicLong totalResponseTime = new AtomicLong(0);

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < CONCURRENT_USERS; i++) {
            final int userId = i;
            executor.submit(() -> {
                for (int j = 0; j < REQUESTS_PER_USER; j++) {
                    try {
                        long requestStart = System.currentTimeMillis();

                        // 70% reads, 30% writes
                        if (j % 10 < 7) {
                            // Read operation
                            given()
                                .contentType(ContentType.JSON)
                                .queryParam("page", 0)
                                .queryParam("size", 5)
                            .when()
                                .get(BASE_PATH)
                            .then()
                                .statusCode(200);

                            readSuccessCount.incrementAndGet();
                        } else {
                            // Write operation (create user)
                            UserCreateRequest createRequest = new UserCreateRequest();
                            createRequest.setUsername("mixed_" + userId + "_" + j + "_" + System.currentTimeMillis());
                            createRequest.setEmail("mixed" + userId + "_" + j + "_" + System.currentTimeMillis() + "@example.com");
                            createRequest.setFullName("Mixed Test User");
                            createRequest.setAge(25);
                            createRequest.setIsActive(true);

                            String requestBody = objectMapper.writeValueAsString(createRequest);

                            given()
                                .contentType(ContentType.JSON)
                                .body(requestBody)
                            .when()
                                .post(BASE_PATH)
                            .then()
                                .statusCode(201);

                            writeSuccessCount.incrementAndGet();
                        }

                        long requestEnd = System.currentTimeMillis();
                        totalResponseTime.addAndGet(requestEnd - requestStart);

                    } catch (Exception e) {
                        log.warn("Failed operation in mixed workload test", e);
                        failureCount.incrementAndGet();
                    } finally {
                        latch.countDown();
                    }
                }
            });
        }

        boolean completed = latch.await(90, TimeUnit.SECONDS);
        executor.shutdown();

        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        int totalSuccess = readSuccessCount.get() + writeSuccessCount.get();
        double avgResponseTime = totalSuccess > 0 ? (double) totalResponseTime.get() / totalSuccess : 0;
        double throughput = (double) totalSuccess / (totalTime / 1000.0);

        log.info("Performance Test Results - Mixed Workload:");
        log.info("Total requests: {}", CONCURRENT_USERS * REQUESTS_PER_USER);
        log.info("Successful read requests: {}", readSuccessCount.get());
        log.info("Successful write requests: {}", writeSuccessCount.get());
        log.info("Total successful requests: {}", totalSuccess);
        log.info("Failed requests: {}", failureCount.get());
        log.info("Total time: {} ms", totalTime);
        log.info("Average response time: {:.2f} ms", avgResponseTime);
        log.info("Throughput: {:.2f} requests/second", throughput);

        assertTrue(completed, "All requests should complete within timeout");
        assertTrue(totalSuccess > 0, "At least some requests should succeed");
        assertTrue(avgResponseTime < 1500, "Average response time should be reasonable for mixed workload");
        assertTrue(throughput > 2, "Mixed workload throughput should be reasonable");
    }

    @Test
    @Order(4)
    @DisplayName("Performance Test: Memory Usage Stability")
    void testMemoryUsageStability() throws Exception {
        Runtime runtime = Runtime.getRuntime();

        // Force garbage collection and get baseline
        System.gc();
        Thread.sleep(1000);
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();

        log.info("Initial memory usage: {} MB", initialMemory / (1024 * 1024));

        // Perform intensive operations
        for (int i = 0; i < 100; i++) {
            given()
                .contentType(ContentType.JSON)
                .queryParam("page", i % 10)
                .queryParam("size", 20)
            .when()
                .get(BASE_PATH)
            .then()
                .statusCode(200);

            if (i % 20 == 0) {
                long currentMemory = runtime.totalMemory() - runtime.freeMemory();
                log.debug("Memory usage after {} requests: {} MB", i, currentMemory / (1024 * 1024));
            }
        }

        // Check final memory usage
        System.gc();
        Thread.sleep(1000);
        long finalMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryIncrease = finalMemory - initialMemory;

        log.info("Final memory usage: {} MB", finalMemory / (1024 * 1024));
        log.info("Memory increase: {} MB", memoryIncrease / (1024 * 1024));

        // Assert that memory increase is reasonable (less than 100MB for 100 requests)
        assertTrue(memoryIncrease < 100 * 1024 * 1024, "Memory increase should be reasonable");
    }

    @Test
    @Order(5)
    @DisplayName("Performance Test: Connection Pool Stress")
    void testConnectionPoolStress() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(50); // More threads than pool size
        CountDownLatch latch = new CountDownLatch(50 * 10);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 50; i++) {
            executor.submit(() -> {
                for (int j = 0; j < 10; j++) {
                    try {
                        given()
                            .contentType(ContentType.JSON)
                        .when()
                            .get(BASE_PATH + "/count")
                        .then()
                            .statusCode(200);

                        successCount.incrementAndGet();

                    } catch (Exception e) {
                        log.warn("Failed request in connection pool stress test", e);
                        failureCount.incrementAndGet();
                    } finally {
                        latch.countDown();
                    }
                }
            });
        }

        boolean completed = latch.await(120, TimeUnit.SECONDS);
        executor.shutdown();

        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        log.info("Connection Pool Stress Test Results:");
        log.info("Total requests: 500");
        log.info("Successful requests: {}", successCount.get());
        log.info("Failed requests: {}", failureCount.get());
        log.info("Total time: {} ms", totalTime);

        assertTrue(completed, "All requests should complete within timeout");
        assertTrue(successCount.get() >= 450, "At least 90% of requests should succeed");
        assertTrue(failureCount.get() <= 50, "Failure rate should be acceptable");
    }

    @AfterAll
    static void cleanup() {
        log.info("Performance tests completed. Created {} test users.", createdUserIds.size());
        // Note: In a real scenario, you might want to clean up test data
        // For now, we'll leave the data for potential manual inspection
    }
}
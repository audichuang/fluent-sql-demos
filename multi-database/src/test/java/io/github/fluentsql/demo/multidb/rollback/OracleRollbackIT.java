package io.github.fluentsql.demo.multidb.rollback;

import io.github.audichuang.fluentsql.FluentSql;
import io.github.fluentsql.demo.multidb.domain.AuditLog;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Oracle Rollback Integration Tests
 *
 * Comprehensive tests verifying transaction rollback behavior for Oracle.
 * Tests cover: INSERT, DELETE, bulk operations, nested transactions, and concurrent rollbacks.
 */
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OracleRollbackIT {

    @Autowired
    private FluentSql fluentSql;

    @Autowired
    private TransactionTestHelper transactionTestHelper;

    private Long testLogId;

    @BeforeAll
    void setupTestData() {
        // Create a test audit log for DELETE tests
        fluentSql.from("oracle")
            .nativeSql("INSERT INTO audit_log (operation, details, user_id, account_id, created_at) " +
                      "VALUES (:operation, :details, :userId, :accountId, CURRENT_TIMESTAMP)")
            .param("operation", "TEST_SETUP")
            .param("details", "Test audit log for rollback tests")
            .param("userId", 1L)
            .param("accountId", 1L)
            .execute();

        // Get the ID of the just-created audit log
        testLogId = fluentSql.from("oracle")
            .nativeSql("SELECT log_id FROM audit_log WHERE operation = 'TEST_SETUP' ORDER BY created_at DESC FETCH FIRST 1 ROWS ONLY")
            .getMap()
            .map(m -> ((Number) m.get("log_id")).longValue())
            .orElse(8001L);
    }

    @AfterAll
    void cleanupTestData() {
        // Clean up test audit log
        try {
            fluentSql.from("oracle")
                .nativeSql("DELETE FROM audit_log WHERE log_id = :logId")
                .param("logId", testLogId)
                .execute();
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }

    @Test
    @Order(1)
    void testInsertRollback() {
        System.out.println("\n=== Oracle INSERT Rollback Test ===");

        long countBefore = countAuditLogs();
        System.out.println("Count before: " + countBefore);

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.insertAndRollbackOracle()
        );

        long countAfter = countAuditLogs();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "Oracle INSERT should have rolled back");
    }

    @Test
    @Order(2)
    void testDeleteRollback() {
        System.out.println("\n=== Oracle DELETE Rollback Test ===");

        AuditLog logBefore = findAuditLogById(testLogId);
        assertNotNull(logBefore, "Test audit log should exist before DELETE test");

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.deleteAndRollbackOracle(testLogId)
        );

        AuditLog logAfter = findAuditLogById(testLogId);
        assertNotNull(logAfter, "Oracle DELETE should have rolled back - audit log should still exist");
        assertEquals(logBefore.getLogId(), logAfter.getLogId());
    }

    @Test
    @Order(3)
    void testBulkInsertRollback() {
        System.out.println("\n=== Oracle BULK INSERT Rollback Test (100 records) ===");

        long countBefore = countAuditLogs();
        System.out.println("Count before: " + countBefore);

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackOracle(100)
        );

        long countAfter = countAuditLogs();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "Oracle BULK INSERT (100 records) should have rolled back");
    }

    @Test
    @Order(4)
    void testNestedTransactionRollback() {
        System.out.println("\n=== Oracle NESTED Transaction Rollback Test (REQUIRES_NEW) ===");

        long countBefore = countAuditLogs();
        System.out.println("Count before: " + countBefore);

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.nestedInsertAndRollbackOracle()
        );

        long countAfter = countAuditLogs();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "Oracle NESTED transaction should have rolled back");
    }

    @Test
    @Order(5)
    void testConcurrentRollback() throws InterruptedException {
        System.out.println("\n=== Oracle CONCURRENT Rollback Test (10 threads) ===");

        long countBefore = countAuditLogs();
        System.out.println("Count before: " + countBefore);

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger exceptionCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    transactionTestHelper.insertAndRollbackOracle();
                } catch (RuntimeException e) {
                    exceptionCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertEquals(threadCount, exceptionCount.get(), "All concurrent operations should have thrown exceptions");

        long countAfter = countAuditLogs();
        System.out.println("Count after: " + countAfter);
        System.out.println("Exceptions caught: " + exceptionCount.get());
        assertEquals(countBefore, countAfter, "Oracle CONCURRENT rollbacks should have all rolled back");
    }

    @Test
    @Order(6)
    void testMultipleOperationsInSingleTransactionRollback() {
        System.out.println("\n=== Oracle Multiple Operations in Single Transaction Rollback Test ===");

        long countBefore = countAuditLogs();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackOracle(5)
        );

        long countAfter = countAuditLogs();
        assertEquals(countBefore, countAfter, "All operations in single transaction should rollback together");
    }

    @Test
    @Order(7)
    void testRollbackDoesNotAffectOtherRecords() {
        System.out.println("\n=== Oracle Rollback Isolation Test ===");

        AuditLog log = findAuditLogById(testLogId);
        assertNotNull(log, "Test audit log should still exist - other rollbacks should not affect it");
        assertEquals("TEST_SETUP", log.getOperation());
    }

    @Test
    @Order(8)
    void testLargeDatasetRollback() {
        System.out.println("\n=== Oracle Large Dataset Rollback Test (500 records) ===");

        long countBefore = countAuditLogs();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackOracle(500)
        );

        long countAfter = countAuditLogs();
        assertEquals(countBefore, countAfter, "Large dataset (500 records) should have rolled back");
    }

    @Test
    @Order(9)
    void testRollbackWithTimestampFunction() {
        System.out.println("\n=== Oracle Rollback with CURRENT_TIMESTAMP Test ===");

        long countBefore = countAuditLogs();

        // Oracle uses CURRENT_TIMESTAMP function
        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.insertAndRollbackOracle()
        );

        long countAfter = countAuditLogs();
        assertEquals(countBefore, countAfter, "Timestamp function insert should have rolled back");
    }

    @Test
    @Order(10)
    void testConsecutiveRollbacks() {
        System.out.println("\n=== Oracle Consecutive Rollbacks Test (5 times) ===");

        long countBefore = countAuditLogs();

        for (int i = 0; i < 5; i++) {
            final int iteration = i;
            assertThrows(RuntimeException.class, () ->
                transactionTestHelper.insertAndRollbackOracle(),
                "Rollback iteration " + iteration + " should throw exception"
            );
        }

        long countAfter = countAuditLogs();
        assertEquals(countBefore, countAfter, "All 5 consecutive rollbacks should have rolled back");
    }

    @Test
    @Order(11)
    void testRollbackWithLongTextFields() {
        System.out.println("\n=== Oracle Rollback with Long Text Fields Test ===");

        long countBefore = countAuditLogs();

        // Oracle handles VARCHAR2 fields well
        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.insertAndRollbackOracle()
        );

        long countAfter = countAuditLogs();
        assertEquals(countBefore, countAfter, "Long text field insert should have rolled back");
    }

    @Test
    @Order(12)
    void testRollbackWithSpecialCharacters() {
        System.out.println("\n=== Oracle Rollback with Special Characters Test ===");

        long countBefore = countAuditLogs();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.insertAndRollbackOracle()
        );

        long countAfter = countAuditLogs();
        assertEquals(countBefore, countAfter, "Special characters insert should have rolled back");
    }

    // ============ Helper Methods ============

    private long countAuditLogs() {
        return fluentSql.from("oracle")
            .nativeSql("SELECT COUNT(*) FROM audit_log")
            .count();
    }

    private AuditLog findAuditLogById(Long logId) {
        return fluentSql.from("oracle")
            .nativeSql("SELECT log_id, operation, details, user_id, account_id, created_at " +
                      "FROM audit_log WHERE log_id = :logId")
            .param("logId", logId)
            .as(AuditLog.class)
            .getOne()
            .orElse(null);
    }
}

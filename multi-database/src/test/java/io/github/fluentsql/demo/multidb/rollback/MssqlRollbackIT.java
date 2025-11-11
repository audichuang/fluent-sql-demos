package io.github.fluentsql.demo.multidb.rollback;

import io.github.audichuang.fluentsql.FluentSql;
import io.github.fluentsql.demo.multidb.domain.Transaction;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SQL Server Rollback Integration Tests
 *
 * Comprehensive tests verifying transaction rollback behavior for SQL Server.
 * Tests cover: INSERT, UPDATE, DELETE, bulk operations, nested transactions, and concurrent rollbacks.
 */
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MssqlRollbackIT {

    @Autowired
    private FluentSql fluentSql;

    @Autowired
    private TransactionTestHelper transactionTestHelper;

    private Long testTransactionId;

    @BeforeAll
    void setupTestData() {
        // Create a test transaction for UPDATE and DELETE tests
        fluentSql.from("mssql")
            .nativeSql("INSERT INTO transactions (user_id, account_id, amount, transaction_type, created_at) " +
                      "VALUES (:userId, :accountId, :amount, :transactionType, GETDATE())")
            .param("userId", 1L)
            .param("accountId", 1L)
            .param("amount", 500.00)
            .param("transactionType", "DEPOSIT")
            .execute();

        // Get the ID of the just-created transaction
        testTransactionId = fluentSql.from("mssql")
            .nativeSql("SELECT TOP 1 transaction_id FROM transactions WHERE user_id = 1 AND amount = 500.00 ORDER BY created_at DESC")
            .getMap()
            .map(m -> ((Number) m.get("transaction_id")).longValue())
            .orElse(8001L);
    }

    @AfterAll
    void cleanupTestData() {
        // Clean up test transaction
        try {
            fluentSql.from("mssql")
                .nativeSql("DELETE FROM transactions WHERE transaction_id = :transactionId")
                .param("transactionId", testTransactionId)
                .execute();
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }

    @Test
    @Order(1)
    void testInsertRollback() {
        System.out.println("\n=== SQL Server INSERT Rollback Test ===");

        long countBefore = countTransactions();
        System.out.println("Count before: " + countBefore);

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.insertAndRollbackMssql()
        );

        long countAfter = countTransactions();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "SQL Server INSERT should have rolled back");
    }

    @Test
    @Order(2)
    void testUpdateRollback() {
        System.out.println("\n=== SQL Server UPDATE Rollback Test ===");

        Transaction txnBefore = findTransactionById(testTransactionId);
        Double originalAmount = txnBefore.getAmount();
        System.out.println("Original amount: " + originalAmount);

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.updateAndRollbackMssql(testTransactionId)
        );

        Transaction txnAfter = findTransactionById(testTransactionId);
        System.out.println("Amount after rollback: " + txnAfter.getAmount());
        assertEquals(originalAmount, txnAfter.getAmount(), "SQL Server UPDATE should have rolled back");
    }

    @Test
    @Order(3)
    void testDeleteRollback() {
        System.out.println("\n=== SQL Server DELETE Rollback Test ===");

        Transaction txnBefore = findTransactionById(testTransactionId);
        assertNotNull(txnBefore, "Test transaction should exist before DELETE test");

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.deleteAndRollbackMssql(testTransactionId)
        );

        Transaction txnAfter = findTransactionById(testTransactionId);
        assertNotNull(txnAfter, "SQL Server DELETE should have rolled back - transaction should still exist");
        assertEquals(txnBefore.getTransactionId(), txnAfter.getTransactionId());
    }

    @Test
    @Order(4)
    void testBulkInsertRollback() {
        System.out.println("\n=== SQL Server BULK INSERT Rollback Test (100 records) ===");

        long countBefore = countTransactions();
        System.out.println("Count before: " + countBefore);

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackMssql(100)
        );

        long countAfter = countTransactions();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "SQL Server BULK INSERT (100 records) should have rolled back");
    }

    @Test
    @Order(5)
    void testNestedTransactionRollback() {
        System.out.println("\n=== SQL Server NESTED Transaction Rollback Test (REQUIRES_NEW) ===");

        long countBefore = countTransactions();
        System.out.println("Count before: " + countBefore);

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.nestedInsertAndRollbackMssql()
        );

        long countAfter = countTransactions();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "SQL Server NESTED transaction should have rolled back");
    }

    @Test
    @Order(6)
    void testConcurrentRollback() throws InterruptedException {
        System.out.println("\n=== SQL Server CONCURRENT Rollback Test (10 threads) ===");

        long countBefore = countTransactions();
        System.out.println("Count before: " + countBefore);

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger exceptionCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    transactionTestHelper.insertAndRollbackMssql();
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

        long countAfter = countTransactions();
        System.out.println("Count after: " + countAfter);
        System.out.println("Exceptions caught: " + exceptionCount.get());
        assertEquals(countBefore, countAfter, "SQL Server CONCURRENT rollbacks should have all rolled back");
    }

    @Test
    @Order(7)
    void testMultipleOperationsInSingleTransactionRollback() {
        System.out.println("\n=== SQL Server Multiple Operations in Single Transaction Rollback Test ===");

        long countBefore = countTransactions();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackMssql(5)
        );

        long countAfter = countTransactions();
        assertEquals(countBefore, countAfter, "All operations in single transaction should rollback together");
    }

    @Test
    @Order(8)
    void testUpdateMultipleFieldsRollback() {
        System.out.println("\n=== SQL Server Update Multiple Fields Rollback Test ===");

        Transaction txnBefore = findTransactionById(testTransactionId);
        Double originalAmount = txnBefore.getAmount();
        String originalType = txnBefore.getTransactionType();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.updateAndRollbackMssql(testTransactionId)
        );

        Transaction txnAfter = findTransactionById(testTransactionId);
        assertEquals(originalAmount, txnAfter.getAmount());
        assertEquals(originalType, txnAfter.getTransactionType());
    }

    @Test
    @Order(9)
    void testRollbackDoesNotAffectOtherRecords() {
        System.out.println("\n=== SQL Server Rollback Isolation Test ===");

        Transaction txn = findTransactionById(testTransactionId);
        assertNotNull(txn, "Test transaction should still exist - other rollbacks should not affect it");
        assertEquals("DEPOSIT", txn.getTransactionType());
    }

    @Test
    @Order(10)
    void testLargeDatasetRollback() {
        System.out.println("\n=== SQL Server Large Dataset Rollback Test (500 records) ===");

        long countBefore = countTransactions();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackMssql(500)
        );

        long countAfter = countTransactions();
        assertEquals(countBefore, countAfter, "Large dataset (500 records) should have rolled back");
    }

    @Test
    @Order(11)
    void testRollbackWithDateTimeFunctions() {
        System.out.println("\n=== SQL Server Rollback with DateTime Functions Test ===");

        long countBefore = countTransactions();

        // SQL Server uses GETDATE() function
        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.insertAndRollbackMssql()
        );

        long countAfter = countTransactions();
        assertEquals(countBefore, countAfter, "DateTime function insert should have rolled back");
    }

    @Test
    @Order(12)
    void testConsecutiveRollbacks() {
        System.out.println("\n=== SQL Server Consecutive Rollbacks Test (5 times) ===");

        long countBefore = countTransactions();

        for (int i = 0; i < 5; i++) {
            final int iteration = i;
            assertThrows(RuntimeException.class, () ->
                transactionTestHelper.insertAndRollbackMssql(),
                "Rollback iteration " + iteration + " should throw exception"
            );
        }

        long countAfter = countTransactions();
        assertEquals(countBefore, countAfter, "All 5 consecutive rollbacks should have rolled back");
    }

    // ============ Helper Methods ============

    private long countTransactions() {
        return fluentSql.from("mssql")
            .nativeSql("SELECT COUNT(*) FROM transactions")
            .count();
    }

    private Transaction findTransactionById(Long transactionId) {
        return fluentSql.from("mssql")
            .nativeSql("SELECT transaction_id, user_id, account_id, amount, transaction_type, created_at " +
                      "FROM transactions WHERE transaction_id = :transactionId")
            .param("transactionId", transactionId)
            .as(Transaction.class)
            .getOne()
            .orElse(null);
    }
}

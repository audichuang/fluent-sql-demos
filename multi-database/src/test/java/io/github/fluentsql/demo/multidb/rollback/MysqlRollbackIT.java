package io.github.fluentsql.demo.multidb.rollback;

import io.github.audichuang.fluentsql.FluentSql;
import io.github.fluentsql.demo.multidb.domain.Account;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MySQL Rollback Integration Tests
 *
 * Comprehensive tests verifying transaction rollback behavior for MySQL.
 * Tests cover: INSERT, UPDATE, DELETE, bulk operations, nested transactions, and concurrent rollbacks.
 */
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MysqlRollbackIT {

    @Autowired
    private FluentSql fluentSql;

    @Autowired
    private TransactionTestHelper transactionTestHelper;

    private Long testAccountId;

    @BeforeAll
    void setupTestData() {
        // Create a test account for UPDATE and DELETE tests
        fluentSql.from("mysql-main")
            .nativeSql("INSERT INTO accounts (account_id, balance, account_type, user_id, created_at, updated_at) " +
                      "VALUES (:accountId, :balance, :accountType, :userId, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
            .param("accountId", 8001L)
            .param("balance", 1000.00)
            .param("accountType", "SAVINGS")
            .param("userId", 1L)
            .execute();
        testAccountId = 8001L;
    }

    @AfterAll
    void cleanupTestData() {
        // Clean up test account
        try {
            fluentSql.from("mysql-main")
                .nativeSql("DELETE FROM accounts WHERE account_id = :accountId")
                .param("accountId", testAccountId)
                .execute();
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }

    @Test
    @Order(1)
    void testInsertRollback() {
        System.out.println("\n=== MySQL INSERT Rollback Test ===");

        long countBefore = countAccounts();
        System.out.println("Count before: " + countBefore);

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.insertAndRollbackMysql()
        );

        long countAfter = countAccounts();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "MySQL INSERT should have rolled back");
    }

    @Test
    @Order(2)
    void testUpdateRollback() {
        System.out.println("\n=== MySQL UPDATE Rollback Test ===");

        Account accountBefore = findAccountById(testAccountId);
        Double originalBalance = accountBefore.getBalance();
        System.out.println("Original balance: " + originalBalance);

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.updateAndRollbackMysql(testAccountId)
        );

        Account accountAfter = findAccountById(testAccountId);
        System.out.println("Balance after rollback: " + accountAfter.getBalance());
        assertEquals(originalBalance, accountAfter.getBalance(), "MySQL UPDATE should have rolled back");
    }

    @Test
    @Order(3)
    void testDeleteRollback() {
        System.out.println("\n=== MySQL DELETE Rollback Test ===");

        Account accountBefore = findAccountById(testAccountId);
        assertNotNull(accountBefore, "Test account should exist before DELETE test");

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.deleteAndRollbackMysql(testAccountId)
        );

        Account accountAfter = findAccountById(testAccountId);
        assertNotNull(accountAfter, "MySQL DELETE should have rolled back - account should still exist");
        assertEquals(accountBefore.getAccountId(), accountAfter.getAccountId());
    }

    @Test
    @Order(4)
    void testBulkInsertRollback() {
        System.out.println("\n=== MySQL BULK INSERT Rollback Test (100 records) ===");

        long countBefore = countAccounts();
        System.out.println("Count before: " + countBefore);

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackMysql(100)
        );

        long countAfter = countAccounts();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "MySQL BULK INSERT (100 records) should have rolled back");
    }

    @Test
    @Order(5)
    void testNestedTransactionRollback() {
        System.out.println("\n=== MySQL NESTED Transaction Rollback Test (REQUIRES_NEW) ===");

        long countBefore = countAccounts();
        System.out.println("Count before: " + countBefore);

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.nestedInsertAndRollbackMysql()
        );

        long countAfter = countAccounts();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "MySQL NESTED transaction should have rolled back");
    }

    @Test
    @Order(6)
    void testConcurrentRollback() throws InterruptedException {
        System.out.println("\n=== MySQL CONCURRENT Rollback Test (10 threads) ===");

        long countBefore = countAccounts();
        System.out.println("Count before: " + countBefore);

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger exceptionCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    transactionTestHelper.insertAndRollbackMysql();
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

        long countAfter = countAccounts();
        System.out.println("Count after: " + countAfter);
        System.out.println("Exceptions caught: " + exceptionCount.get());
        assertEquals(countBefore, countAfter, "MySQL CONCURRENT rollbacks should have all rolled back");
    }

    @Test
    @Order(7)
    void testMultipleOperationsInSingleTransactionRollback() {
        System.out.println("\n=== MySQL Multiple Operations in Single Transaction Rollback Test ===");

        long countBefore = countAccounts();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackMysql(5)
        );

        long countAfter = countAccounts();
        assertEquals(countBefore, countAfter, "All operations in single transaction should rollback together");
    }

    @Test
    @Order(8)
    void testUpdateMultipleFieldsRollback() {
        System.out.println("\n=== MySQL Update Multiple Fields Rollback Test ===");

        Account accountBefore = findAccountById(testAccountId);
        Double originalBalance = accountBefore.getBalance();
        String originalType = accountBefore.getAccountType();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.updateAndRollbackMysql(testAccountId)
        );

        Account accountAfter = findAccountById(testAccountId);
        assertEquals(originalBalance, accountAfter.getBalance());
        assertEquals(originalType, accountAfter.getAccountType());
    }

    @Test
    @Order(9)
    void testRollbackDoesNotAffectOtherRecords() {
        System.out.println("\n=== MySQL Rollback Isolation Test ===");

        Account account = findAccountById(testAccountId);
        assertNotNull(account, "Test account should still exist - other rollbacks should not affect it");
        assertEquals("SAVINGS", account.getAccountType());
    }

    @Test
    @Order(10)
    void testLargeDatasetRollback() {
        System.out.println("\n=== MySQL Large Dataset Rollback Test (500 records) ===");

        long countBefore = countAccounts();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackMysql(500)
        );

        long countAfter = countAccounts();
        assertEquals(countBefore, countAfter, "Large dataset (500 records) should have rolled back");
    }

    @Test
    @Order(11)
    void testRollbackWithDecimalPrecision() {
        System.out.println("\n=== MySQL Rollback with Decimal Precision Test ===");

        long countBefore = countAccounts();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.insertAndRollbackMysql()
        );

        long countAfter = countAccounts();
        assertEquals(countBefore, countAfter, "Decimal data insert should have rolled back");
    }

    @Test
    @Order(12)
    void testConsecutiveRollbacks() {
        System.out.println("\n=== MySQL Consecutive Rollbacks Test (5 times) ===");

        long countBefore = countAccounts();

        for (int i = 0; i < 5; i++) {
            final int iteration = i;
            assertThrows(RuntimeException.class, () ->
                transactionTestHelper.insertAndRollbackMysql(),
                "Rollback iteration " + iteration + " should throw exception"
            );
        }

        long countAfter = countAccounts();
        assertEquals(countBefore, countAfter, "All 5 consecutive rollbacks should have rolled back");
    }

    // ============ Helper Methods ============

    private long countAccounts() {
        return fluentSql.from("mysql-main")
            .nativeSql("SELECT COUNT(*) FROM accounts")
            .count();
    }

    private Account findAccountById(Long accountId) {
        return fluentSql.from("mysql-main")
            .nativeSql("SELECT account_id, balance, account_type, user_id, created_at, updated_at FROM accounts WHERE account_id = :accountId")
            .param("accountId", accountId)
            .as(Account.class)
            .getOne()
            .orElse(null);
    }
}

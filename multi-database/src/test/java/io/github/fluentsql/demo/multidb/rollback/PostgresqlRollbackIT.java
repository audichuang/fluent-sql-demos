package io.github.fluentsql.demo.multidb.rollback;

import io.github.audichuang.fluentsql.FluentSql;
import io.github.fluentsql.demo.multidb.domain.User;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PostgreSQL Rollback Integration Tests
 *
 * Comprehensive tests verifying transaction rollback behavior for PostgreSQL.
 * Tests cover: INSERT, UPDATE, DELETE, bulk operations, nested transactions, and concurrent rollbacks.
 */
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PostgresqlRollbackIT {

    @Autowired
    private FluentSql fluentSql;

    @Autowired
    private TransactionTestHelper transactionTestHelper;

    private Long testUserId;

    @BeforeAll
    void setupTestData() {
        // Create a test user for UPDATE and DELETE tests
        fluentSql.from("postgresql-ai")
            .nativeSql("INSERT INTO users (user_id, user_name, email, age, is_active, created_at, updated_at) " +
                      "VALUES (:userId, :userName, :email, :age, :isActive, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
            .param("userId", 8001L)
            .param("userName", "Test User for Rollback")
            .param("email", "rollback@example.com")
            .param("age", 30)
            .param("isActive", true)
            .execute();
        testUserId = 8001L;
    }

    @AfterAll
    void cleanupTestData() {
        // Clean up test user
        try {
            fluentSql.from("postgresql-ai")
                .nativeSql("DELETE FROM users WHERE user_id = :userId")
                .param("userId", testUserId)
                .execute();
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }

    @Test
    @Order(1)
    void testInsertRollback() {
        System.out.println("\n=== PostgreSQL INSERT Rollback Test ===");

        // Get count before
        long countBefore = countUsers();
        System.out.println("Count before: " + countBefore);

        // Attempt insert that will rollback
        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.insertAndRollbackPostgresql()
        );

        // Verify rollback occurred
        long countAfter = countUsers();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "PostgreSQL INSERT should have rolled back");
    }

    @Test
    @Order(2)
    void testUpdateRollback() {
        System.out.println("\n=== PostgreSQL UPDATE Rollback Test ===");

        // Get original user name
        User userBefore = findUserById(testUserId);
        String originalName = userBefore.getUserName();
        System.out.println("Original name: " + originalName);

        // Attempt update that will rollback
        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.updateAndRollbackPostgresql(testUserId)
        );

        // Verify rollback occurred
        User userAfter = findUserById(testUserId);
        System.out.println("Name after rollback: " + userAfter.getUserName());
        assertEquals(originalName, userAfter.getUserName(), "PostgreSQL UPDATE should have rolled back");
    }

    @Test
    @Order(3)
    void testDeleteRollback() {
        System.out.println("\n=== PostgreSQL DELETE Rollback Test ===");

        // Verify user exists
        User userBefore = findUserById(testUserId);
        assertNotNull(userBefore, "Test user should exist before DELETE test");

        // Attempt delete that will rollback
        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.deleteAndRollbackPostgresql(testUserId)
        );

        // Verify rollback occurred - user should still exist
        User userAfter = findUserById(testUserId);
        assertNotNull(userAfter, "PostgreSQL DELETE should have rolled back - user should still exist");
        assertEquals(userBefore.getUserId(), userAfter.getUserId());
    }

    @Test
    @Order(4)
    void testBulkInsertRollback() {
        System.out.println("\n=== PostgreSQL BULK INSERT Rollback Test (100 records) ===");

        // Get count before
        long countBefore = countUsers();
        System.out.println("Count before: " + countBefore);

        // Attempt bulk insert that will rollback
        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackPostgresql(100)
        );

        // Verify rollback occurred - all 100 inserts should be rolled back
        long countAfter = countUsers();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "PostgreSQL BULK INSERT (100 records) should have rolled back");
    }

    @Test
    @Order(5)
    void testNestedTransactionRollback() {
        System.out.println("\n=== PostgreSQL NESTED Transaction Rollback Test (REQUIRES_NEW) ===");

        // Get count before
        long countBefore = countUsers();
        System.out.println("Count before: " + countBefore);

        // Attempt nested transaction insert that will rollback
        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.nestedInsertAndRollbackPostgresql()
        );

        // Verify rollback occurred
        long countAfter = countUsers();
        System.out.println("Count after: " + countAfter);
        assertEquals(countBefore, countAfter, "PostgreSQL NESTED transaction should have rolled back");
    }

    @Test
    @Order(6)
    void testConcurrentRollback() throws InterruptedException {
        System.out.println("\n=== PostgreSQL CONCURRENT Rollback Test (10 threads) ===");

        // Get count before
        long countBefore = countUsers();
        System.out.println("Count before: " + countBefore);

        // Execute 10 concurrent insert operations that will all rollback
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger exceptionCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    transactionTestHelper.insertAndRollbackPostgresql();
                } catch (RuntimeException e) {
                    exceptionCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // Verify all operations threw exceptions (rolled back)
        assertEquals(threadCount, exceptionCount.get(), "All concurrent operations should have thrown exceptions");

        // Verify rollback occurred - count should be unchanged
        long countAfter = countUsers();
        System.out.println("Count after: " + countAfter);
        System.out.println("Exceptions caught: " + exceptionCount.get());
        assertEquals(countBefore, countAfter, "PostgreSQL CONCURRENT rollbacks should have all rolled back");
    }

    @Test
    @Order(7)
    void testMultipleOperationsInSingleTransactionRollback() {
        System.out.println("\n=== PostgreSQL Multiple Operations in Single Transaction Rollback Test ===");

        long countBefore = countUsers();

        // This test verifies that multiple operations in a single transaction all rollback together
        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackPostgresql(5)
        );

        long countAfter = countUsers();
        assertEquals(countBefore, countAfter, "All operations in single transaction should rollback together");
    }

    @Test
    @Order(8)
    void testUpdateMultipleFieldsRollback() {
        System.out.println("\n=== PostgreSQL Update Multiple Fields Rollback Test ===");

        User userBefore = findUserById(testUserId);
        String originalName = userBefore.getUserName();
        Integer originalAge = userBefore.getAge();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.updateAndRollbackPostgresql(testUserId)
        );

        User userAfter = findUserById(testUserId);
        assertEquals(originalName, userAfter.getUserName());
        assertEquals(originalAge, userAfter.getAge());
    }

    @Test
    @Order(9)
    void testRollbackDoesNotAffectOtherRecords() {
        System.out.println("\n=== PostgreSQL Rollback Isolation Test ===");

        // Verify our test user still exists after all previous rollback tests
        User user = findUserById(testUserId);
        assertNotNull(user, "Test user should still exist - other rollbacks should not affect it");
        assertEquals("Test User for Rollback", user.getUserName());
    }

    @Test
    @Order(10)
    void testLargeDatasetRollback() {
        System.out.println("\n=== PostgreSQL Large Dataset Rollback Test (500 records) ===");

        long countBefore = countUsers();

        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.bulkInsertAndRollbackPostgresql(500)
        );

        long countAfter = countUsers();
        assertEquals(countBefore, countAfter, "Large dataset (500 records) should have rolled back");
    }

    @Test
    @Order(11)
    void testRollbackWithComplexData() {
        System.out.println("\n=== PostgreSQL Rollback with Complex Data Test ===");

        long countBefore = countUsers();

        // This test uses the standard rollback method which includes various data types
        assertThrows(RuntimeException.class, () ->
            transactionTestHelper.insertAndRollbackPostgresql()
        );

        long countAfter = countUsers();
        assertEquals(countBefore, countAfter, "Complex data insert should have rolled back");
    }

    @Test
    @Order(12)
    void testConsecutiveRollbacks() {
        System.out.println("\n=== PostgreSQL Consecutive Rollbacks Test (5 times) ===");

        long countBefore = countUsers();

        // Execute 5 consecutive rollback operations
        for (int i = 0; i < 5; i++) {
            final int iteration = i;
            assertThrows(RuntimeException.class, () ->
                transactionTestHelper.insertAndRollbackPostgresql(),
                "Rollback iteration " + iteration + " should throw exception"
            );
        }

        long countAfter = countUsers();
        assertEquals(countBefore, countAfter, "All 5 consecutive rollbacks should have rolled back");
    }

    // ============ Helper Methods ============

    private long countUsers() {
        return fluentSql.from("postgresql-ai")
            .nativeSql("SELECT COUNT(*) FROM users")
            .count();
    }

    private User findUserById(Long userId) {
        return fluentSql.from("postgresql-ai")
            .nativeSql("SELECT user_id, user_name, email, age, is_active, created_at, updated_at FROM users WHERE user_id = :userId")
            .param("userId", userId)
            .as(User.class)
            .getOne()
            .orElse(null);
    }

    private List<User> findAllUsers() {
        return fluentSql.from("postgresql-ai")
            .nativeSql("SELECT user_id, user_name, email, age, is_active, created_at, updated_at FROM users ORDER BY created_at DESC")
            .as(User.class)
            .getList();
    }
}

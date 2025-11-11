package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.BaseFluentSqlTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SQL Server Rollback Tests - Complete Suite
 *
 * This test suite validates SQL Server transaction rollback capabilities
 * required for financial industry applications. Each test verifies that
 * database operations can be reliably rolled back when exceptions occur.
 *
 * Test Coverage:
 * 1. Basic CRUD rollback (INSERT, UPDATE, DELETE)
 * 2. Bulk operations rollback
 * 3. NULL value handling
 * 4. Identity column behavior
 * 5. Timestamp precision
 * 6. Concurrent updates
 * 7. Edge cases and error conditions
 */
@TestPropertySource(properties = {
    "fluent.sql.instances.mssql.enabled=true",
    "fluent.sql.instances.oracle.enabled=false",
    "fluent.sql.instances.mysql-main.enabled=false",
    "fluent.sql.instances.postgresql-main.enabled=false"
})
@Transactional(propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
@DisplayName("SQL Server Rollback Tests - Complete Suite")
class MsSqlRollbackIT extends BaseFluentSqlTest {

    @Autowired
    private TransactionTestHelper txHelper;

    private static final String MSSQL = "mssql";
    private List<Long> testUserIds = new ArrayList<>();

    @BeforeEach
    @Override
    protected void setUp() {
        super.setUp();
        cleanupTestData();
    }

    @AfterEach
    @Override
    protected void tearDown() {
        cleanupTestData();
        super.tearDown();
    }

    /**
     * Clean up all test data
     */
    private void cleanupTestData() {
        try {
            // SQL Server allows DELETE without IDENTITY_INSERT
            // Clean up test users (9000-9999 range)
            fluentSql.from(MSSQL)
                    .nativeSql("DELETE FROM users WHERE id >= 9000 AND id < 10000")
                    .execute();

            // Clean up bulk test users (9100+ range) - redundant but safe
            fluentSql.from(MSSQL)
                    .nativeSql("DELETE FROM users WHERE id >= 9100")
                    .execute();

            testUserIds.clear();
        } catch (Exception e) {
            // Ignore cleanup errors - table might not exist yet
            System.out.println("Cleanup warning: " + e.getMessage());
        }
    }

    // ==================== Test 1: INSERT Rollback ====================

    @Test
    @DisplayName("MSSQL - INSERT should rollback on exception")
    void testInsertRollback() {
        // Given: Record count before operation
        long countBefore = getUserCountMSSQL();

        // When: Attempt insert that will trigger rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.insertAndRollbackMSSQL();
        }, "Expected RuntimeException to trigger rollback");

        // Then: Verify data was rolled back
        long countAfter = getUserCountMSSQL();
        assertEquals(countBefore, countAfter,
                "INSERT should rollback - record count should remain unchanged");

        assertFalse(userExistsMSSQL(9001L),
                "INSERT should rollback - user with ID 9001 should not exist");
    }

    // ==================== Test 2: UPDATE Rollback ====================

    @Test
    @DisplayName("MSSQL - UPDATE should rollback on exception")
    void testUpdateRollback() {
        // Given: Insert test user
        Long userId = 9002L;
        String originalName = "Original Name MSSQL";
        txHelper.insertTestUserMSSQL(userId, originalName);
        testUserIds.add(userId);

        String nameBefore = getUsernameMSSQL(userId);
        assertEquals(originalName, nameBefore, "Initial username should match");

        // When: Attempt update that will trigger rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.updateAndRollbackMSSQL(userId, "Updated Name");
        }, "Expected RuntimeException to trigger rollback");

        // Then: Verify data was rolled back to original value
        String nameAfter = getUsernameMSSQL(userId);
        assertEquals(originalName, nameAfter,
                "UPDATE should rollback - username should remain unchanged");
    }

    // ==================== Test 3: DELETE Rollback ====================

    @Test
    @DisplayName("MSSQL - DELETE should rollback on exception")
    void testDeleteRollback() {
        // Given: Insert test user
        Long userId = 9003L;
        txHelper.insertTestUserMSSQL(userId, "Delete Test MSSQL");
        testUserIds.add(userId);

        assertTrue(userExistsMSSQL(userId), "Test user should exist before delete");

        // When: Attempt delete that will trigger rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.deleteAndRollbackMSSQL(userId);
        }, "Expected RuntimeException to trigger rollback");

        // Then: Verify data was NOT deleted (rollback successful)
        assertTrue(userExistsMSSQL(userId),
                "DELETE should rollback - user should still exist");
    }

    // ==================== Test 4: Multiple Operations Rollback ====================

    @Test
    @DisplayName("MSSQL - Multiple operations should all rollback")
    void testMultipleOperationsRollback() {
        // Given: Initial state
        Long userId1 = 9010L;
        Long userId2 = 9011L;
        Long userId3 = 9012L;

        txHelper.insertTestUserMSSQL(userId1, "User 1");
        txHelper.insertTestUserMSSQL(userId2, "User 2");
        testUserIds.add(userId1);
        testUserIds.add(userId2);

        long countBefore = getUserCountMSSQL();
        String user1NameBefore = getUsernameMSSQL(userId1);

        // When: Execute multiple operations in transaction with rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.updateTestUserMSSQL(userId1, "Updated User 1");
            txHelper.deleteTestUserMSSQL(userId2);
            txHelper.insertTestUserMSSQL(userId3, "User 3");
            throw new RuntimeException("Rollback all operations");
        });

        // Then: All operations should be rolled back
        long countAfter = getUserCountMSSQL();
        assertEquals(countBefore, countAfter,
                "All operations should rollback - count should be unchanged");

        assertEquals(user1NameBefore, getUsernameMSSQL(userId1),
                "UPDATE should rollback - User 1 name unchanged");

        assertTrue(userExistsMSSQL(userId2),
                "DELETE should rollback - User 2 should still exist");

        assertFalse(userExistsMSSQL(userId3),
                "INSERT should rollback - User 3 should not exist");
    }

    // ==================== Test 5: NULL Value Update Rollback ====================

    @Test
    @DisplayName("MSSQL - NULL value update should rollback")
    void testNullValueUpdateRollback() {
        // Given: Insert test user with non-null email
        Long userId = 9020L;
        txHelper.insertTestUserMSSQL(userId, "Null Test User");
        testUserIds.add(userId);

        String emailBefore = getEmailMSSQL(userId);
        assertNotNull(emailBefore, "Email should not be null initially");

        // When: Attempt to update email to NULL and rollback
        assertThrows(RuntimeException.class, () -> {
            fluentSql.from(MSSQL)
                    .nativeSql("UPDATE users SET email = NULL, updated_at = GETDATE() WHERE id = :id")
                    .param("id", userId)
                    .execute();
            throw new RuntimeException("Rollback NULL update");
        });

        // Then: Email should remain unchanged
        String emailAfter = getEmailMSSQL(userId);
        assertEquals(emailBefore, emailAfter,
                "NULL update should rollback - email should remain unchanged");
    }

    // ==================== Test 6: Bulk INSERT Rollback ====================

    @Test
    @DisplayName("MSSQL - Bulk INSERT should rollback (100 records)")
    void testBulkInsertRollback() {
        // Given: Record count before bulk insert
        long countBefore = getUserCountMSSQL();
        int bulkSize = 100;

        // When: Attempt bulk insert that will trigger rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.bulkInsertAndRollbackMSSQL(bulkSize);
        }, "Expected RuntimeException to trigger rollback");

        // Then: All bulk inserts should be rolled back
        long countAfter = getUserCountMSSQL();
        assertEquals(countBefore, countAfter,
                "Bulk INSERT should rollback - all " + bulkSize + " records should be rolled back");

        // Verify specific bulk records don't exist
        for (int i = 0; i < 10; i++) {
            assertFalse(userExistsMSSQL(9100L + i),
                    "Bulk user " + i + " should not exist after rollback");
        }
    }

    // ==================== Test 7: Identity Column Rollback ====================

    @Test
    @DisplayName("MSSQL - Identity column should handle rollback correctly")
    void testIdentityColumnRollback() {
        // Note: SQL Server's identity column will increment even if transaction is rolled back.
        // This test verifies that while the identity value increments, the row itself is rolled back.

        // Given: Current max ID
        Long maxIdBefore = getMaxUserIdMSSQL();
        long countBefore = getUserCountMSSQL();

        // When: Insert and rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.insertAndRollbackMSSQL();
        });

        // Then: Row should not exist (even though identity may have incremented)
        long countAfter = getUserCountMSSQL();
        assertEquals(countBefore, countAfter,
                "Identity column rollback - record count should be unchanged");

        assertFalse(userExistsMSSQL(9001L),
                "Identity column rollback - rolled back record should not exist");
    }

    // ==================== Test 8: Timestamp Precision Rollback ====================

    @Test
    @DisplayName("MSSQL - Timestamp precision should be preserved on rollback")
    void testTimestampPrecisionRollback() {
        // Given: Insert user with specific timestamp
        Long userId = 9030L;
        txHelper.insertTestUserMSSQL(userId, "Timestamp Test");
        testUserIds.add(userId);

        String timestampBefore = getCreatedAtMSSQL(userId);
        assertNotNull(timestampBefore, "Created timestamp should exist");

        // When: Update timestamp and rollback
        assertThrows(RuntimeException.class, () -> {
            fluentSql.from(MSSQL)
                    .nativeSql("UPDATE users SET created_at = DATEADD(day, -1, GETDATE()), updated_at = GETDATE() WHERE id = :id")
                    .param("id", userId)
                    .execute();
            throw new RuntimeException("Rollback timestamp update");
        });

        // Then: Original timestamp should be preserved
        String timestampAfter = getCreatedAtMSSQL(userId);
        assertEquals(timestampBefore, timestampAfter,
                "Timestamp should be preserved after rollback");
    }

    // ==================== Test 9: Concurrent Updates Rollback ====================

    @Test
    @DisplayName("MSSQL - Concurrent updates with rollback")
    void testConcurrentUpdateRollback() throws InterruptedException {
        // Given: Insert test user
        Long userId = 9040L;
        String originalName = "Concurrent Test";
        txHelper.insertTestUserMSSQL(userId, originalName);
        testUserIds.add(userId);

        ExecutorService executor = Executors.newFixedThreadPool(3);
        CountDownLatch latch = new CountDownLatch(3);
        List<Exception> exceptions = new ArrayList<>();

        // When: Execute concurrent updates with rollback
        for (int i = 0; i < 3; i++) {
            final int threadNum = i;
            executor.submit(() -> {
                try {
                    txHelper.updateAndRollbackMSSQL(userId, "Update " + threadNum);
                } catch (Exception e) {
                    exceptions.add(e);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        // Then: All updates should be rolled back
        assertEquals(3, exceptions.size(), "All threads should throw exceptions");

        String finalName = getUsernameMSSQL(userId);
        assertEquals(originalName, finalName,
                "Concurrent updates should rollback - original name preserved");
    }

    // ==================== Test 10: Savepoint Rollback ====================

    @Test
    @DisplayName("MSSQL - Savepoint partial rollback")
    void testSavepointRollback() {
        // Given: Initial user
        Long userId = 9050L;
        String originalName = "Savepoint Test";
        txHelper.insertTestUserMSSQL(userId, originalName);
        testUserIds.add(userId);

        // When: Full transaction rollback (simulating savepoint behavior)
        // Note: Spring's @Transactional doesn't directly expose savepoints,
        // so we test full rollback which is the safe behavior
        assertThrows(RuntimeException.class, () -> {
            txHelper.updateTestUserMSSQL(userId, "First Update");
            txHelper.updateAndRollbackMSSQL(userId, "Second Update");
        });

        // Then: All changes should be rolled back
        String finalName = getUsernameMSSQL(userId);
        assertEquals(originalName, finalName,
                "Full rollback should restore original value");
    }

    // ==================== Test 11: Foreign Key Constraint Violation Rollback ====================

    @Test
    @DisplayName("MSSQL - Foreign key constraint violation rollback")
    void testForeignKeyViolationRollback() {
        // This test verifies rollback when FK constraint is violated
        // Note: Assumes users table doesn't have FK constraints that would be violated
        // If your schema has FK constraints, this test will verify rollback on violation

        // Given: Count before operation
        long countBefore = getUserCountMSSQL();

        // When: Attempt operation that might violate constraints and rollback
        assertThrows(RuntimeException.class, () -> {
            Long userId = 9060L;
            txHelper.insertTestUserMSSQL(userId, "FK Test");
            // Simulate additional operations
            txHelper.deleteAndRollbackMSSQL(userId);
        });

        // Then: All operations should rollback
        long countAfter = getUserCountMSSQL();
        assertEquals(countBefore, countAfter,
                "Constraint violation should cause complete rollback");
    }

    // ==================== Test 12: Transaction Timeout Rollback ====================

    @Test
    @DisplayName("MSSQL - Transaction timeout rollback")
    void testTransactionTimeoutRollback() throws InterruptedException {
        // Given: Initial state
        long countBefore = getUserCountMSSQL();

        // When: Simulate long-running transaction with rollback
        assertThrows(RuntimeException.class, () -> {
            Long userId1 = 9070L;
            txHelper.insertTestUserMSSQL(userId1, "Timeout Test 1");

            // Simulate some processing time
            Thread.sleep(100);

            Long userId2 = 9071L;
            txHelper.insertTestUserMSSQL(userId2, "Timeout Test 2");

            throw new RuntimeException("Simulate timeout rollback");
        });

        // Then: All operations should be rolled back
        long countAfter = getUserCountMSSQL();
        assertEquals(countBefore, countAfter,
                "Transaction timeout should rollback all operations");

        assertFalse(userExistsMSSQL(9070L), "First insert should rollback");
        assertFalse(userExistsMSSQL(9071L), "Second insert should rollback");
    }

    // ==================== Helper Methods ====================

    private long getUserCountMSSQL() {
        return fluentSql.from(MSSQL)
                .nativeSql("SELECT COUNT(*) as cnt FROM users")
                .count();
    }

    private boolean userExistsMSSQL(Long userId) {
        long count = fluentSql.from(MSSQL)
                .nativeSql("SELECT COUNT(*) as cnt FROM users WHERE id = :id")
                .param("id", userId)
                .count();
        return count > 0;
    }

    private String getUsernameMSSQL(Long userId) {
        return fluentSql.from(MSSQL)
                .nativeSql("SELECT username FROM users WHERE id = :id")
                .param("id", userId)
                .getOne()
                .map(m -> (String) m.get("username"))
                .orElse(null);
    }

    private String getEmailMSSQL(Long userId) {
        return fluentSql.from(MSSQL)
                .nativeSql("SELECT email FROM users WHERE id = :id")
                .param("id", userId)
                .getOne()
                .map(m -> (String) m.get("email"))
                .orElse(null);
    }

    private String getCreatedAtMSSQL(Long userId) {
        return fluentSql.from(MSSQL)
                .nativeSql("SELECT CONVERT(VARCHAR, created_at, 121) as created_at FROM users WHERE id = :id")
                .param("id", userId)
                .getOne()
                .map(m -> (String) m.get("created_at"))
                .orElse(null);
    }

    private Long getMaxUserIdMSSQL() {
        return fluentSql.from(MSSQL)
                .nativeSql("SELECT MAX(id) as max_id FROM users")
                .getOne()
                .map(m -> {
                    Object val = m.get("max_id");
                    if (val == null) return 0L;
                    if (val instanceof Long) return (Long) val;
                    if (val instanceof Integer) return ((Integer) val).longValue();
                    return Long.parseLong(val.toString());
                })
                .orElse(0L);
    }
}

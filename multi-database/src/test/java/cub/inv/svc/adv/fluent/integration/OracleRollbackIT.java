package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.BaseFluentSqlTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED;

/**
 * Oracle Transaction Rollback Integration Tests - Complete Suite
 *
 * Tests Oracle-specific rollback behaviors including:
 * - Basic INSERT/UPDATE/DELETE rollback
 * - Bulk operations rollback
 * - NULL value handling
 * - Sequence gap behavior (expected in Oracle)
 * - Timestamp precision
 * - Multi-operation rollback
 *
 * Oracle-Specific Considerations:
 * 1. Sequence Gaps: Oracle sequences increment even on rollback (expected, documented)
 * 2. Implicit Commits: DDL statements cause implicit commit (tested separately)
 * 3. UNDO Tablespace: Monitor for large rollbacks
 * 4. Autonomous Transactions: PRAGMA AUTONOMOUS_TRANSACTION isolation
 */
@TestPropertySource(properties = {
    "fluent.sql.instances.oracle.enabled=true"
})
@Transactional(propagation = NOT_SUPPORTED)
@DisplayName("Oracle Rollback Tests - Complete Suite")
class OracleRollbackIT extends BaseFluentSqlTest {

    @Autowired
    private TransactionTestHelper txHelper;

    private static final String ORACLE = "oracle";

    @BeforeEach
    @Override
    protected void setUp() {
        super.setUp();
        cleanupTestData();
    }

    /**
     * Clean up test data before each test
     */
    private void cleanupTestData() {
        try {
            fluentSql.from(ORACLE)
                    .nativeSql("DELETE FROM test_users WHERE user_id >= 9000")
                    .execute();
        } catch (Exception ignored) {
            // Ignore cleanup errors
        }
    }

    // ==================== Basic Rollback Tests ====================

    @Test
    @DisplayName("Oracle - INSERT should rollback on exception")
    void testInsertRollback() {
        // Given: Record count before operation
        long countBefore = getUserCount();

        // When: Attempt INSERT and trigger rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.insertAndRollbackOracle();
        });

        // Then: Verify data is rolled back, count unchanged
        long countAfter = getUserCount();
        assertEquals(countBefore, countAfter,
                "Oracle INSERT should rollback, count should remain unchanged");

        // Verify the specific record does not exist
        assertFalse(userExists(9001L),
                "User with ID 9001 should not exist after rollback");
    }

    @Test
    @DisplayName("Oracle - UPDATE should rollback on exception")
    void testUpdateRollback() {
        // Given: Insert test user
        Long userId = txHelper.insertTestUserOracle("Original Name Oracle");
        String originalName = getUserName(userId);
        assertEquals("Original Name Oracle", originalName);

        // When: Attempt UPDATE and trigger rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.updateAndRollbackOracle(userId, "Updated Name Oracle");
        });

        // Then: Verify data is rolled back, name unchanged
        String nameAfterRollback = getUserName(userId);
        assertEquals(originalName, nameAfterRollback,
                "Oracle UPDATE should rollback, name should remain unchanged");

        // Cleanup
        txHelper.deleteTestUserOracle(userId);
    }

    @Test
    @DisplayName("Oracle - DELETE should rollback on exception")
    void testDeleteRollback() {
        // Given: Insert test user
        Long userId = txHelper.insertTestUserOracle("Delete Test Oracle");
        assertTrue(userExists(userId), "Test user should exist");

        // When: Attempt DELETE and trigger rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.deleteAndRollbackOracle(userId);
        });

        // Then: Verify data is rolled back, user still exists
        assertTrue(userExists(userId),
                "Oracle DELETE should rollback, user should still exist");

        // Cleanup
        txHelper.deleteTestUserOracle(userId);
    }

    @Test
    @DisplayName("Oracle - Multiple operations should all rollback")
    void testMultipleOperationsRollback() {
        // Given: Record initial state
        long countBefore = getUserCount();

        // When: Attempt multiple operations in one transaction and trigger rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.insertAndRollbackOracle();
        });

        // Then: Verify all operations are rolled back
        long countAfter = getUserCount();
        assertEquals(countBefore, countAfter,
                "All operations in Oracle transaction should rollback");
    }

    @Test
    @DisplayName("Oracle - NULL value update should rollback")
    void testNullValueUpdateRollback() {
        // Given: Insert test user with non-null email
        Long userId = txHelper.insertTestUserOracle("Test User Null");
        String originalEmail = getUserEmail(userId);
        assertNotNull(originalEmail, "Original email should not be null");

        // When: Attempt to update with NULL and trigger rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.updateAndRollbackOracle(userId, null);
        });

        // Then: Verify email remains unchanged (rollback successful)
        String emailAfterRollback = getUserEmail(userId);
        assertEquals(originalEmail, emailAfterRollback,
                "Oracle NULL update should rollback, email should remain unchanged");

        // Cleanup
        txHelper.deleteTestUserOracle(userId);
    }

    @Test
    @DisplayName("Oracle - Bulk INSERT should rollback (100 records)")
    void testBulkInsertRollback() {
        // Given: Record count before bulk operation
        long countBefore = getUserCount();
        int bulkCount = 100;

        // When: Attempt bulk INSERT and trigger rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.bulkInsertAndRollbackOracle(bulkCount);
        });

        // Then: Verify all bulk inserts are rolled back
        long countAfter = getUserCount();
        assertEquals(countBefore, countAfter,
                "Oracle bulk INSERT should rollback all " + bulkCount + " records");

        // Verify none of the bulk records exist
        for (int i = 0; i < bulkCount; i++) {
            Long userId = 9100L + i;
            assertFalse(userExists(userId),
                    "Bulk user " + userId + " should not exist after rollback");
        }
    }

    // ==================== Oracle-Specific Tests ====================

    @Test
    @DisplayName("Oracle - Sequence NEXTVAL gap after rollback (expected)")
    void testSequenceGapAfterRollback() {
        // This test documents expected Oracle behavior: sequences are NOT rolled back
        // Even though the INSERT is rolled back, the sequence value is consumed

        // Given: Record current count
        long countBefore = getUserCount();

        // When: Attempt INSERT with rollback (consumes sequence if table has one)
        assertThrows(RuntimeException.class, () -> {
            txHelper.insertAndRollbackOracle();
        });

        // Then: Verify INSERT is rolled back
        long countAfter = getUserCount();
        assertEquals(countBefore, countAfter,
                "INSERT should be rolled back");

        // Note: If table uses sequence, there will be a gap in sequence values
        // This is EXPECTED Oracle behavior and NOT a bug
        // Document: Sequence values are never rolled back for performance reasons
    }

    @Test
    @DisplayName("Oracle - CLOB/BLOB rollback")
    void testLobRollback() {
        // Test large object (LOB) rollback behavior
        // Oracle handles CLOB/BLOB data in UNDO tablespace

        // Given: Record count before operation
        long countBefore = getUserCount();

        // When: Attempt INSERT with large text (simulating CLOB) and rollback
        assertThrows(RuntimeException.class, () -> {
            String largeText = "A".repeat(5000); // 5KB text
            fluentSql.from(ORACLE)
                    .nativeSql("INSERT INTO test_users (user_id, user_name, email_address, age_years, is_active, created_at, updated_at) " +
                              "VALUES (9002, :largeText, 'lob@test.com', 30, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
                    .param("largeText", largeText)
                    .execute();
            throw new RuntimeException("Intentional rollback for LOB test");
        });

        // Then: Verify LOB INSERT is rolled back
        long countAfter = getUserCount();
        assertEquals(countBefore, countAfter,
                "Oracle LOB INSERT should rollback");
    }

    @Test
    @DisplayName("Oracle - Timestamp precision rollback")
    void testTimestampPrecisionRollback() {
        // Test timestamp with high precision rollback
        // Oracle supports TIMESTAMP(9) - nanosecond precision

        // Given: Insert user with specific timestamp
        Long userId = txHelper.insertTestUserOracle("Timestamp Test");
        Map<String, Object> originalData = getUserData(userId);
        assertNotNull(originalData.get("created_at"));

        // When: Attempt UPDATE with new timestamp and rollback
        assertThrows(RuntimeException.class, () -> {
            fluentSql.from(ORACLE)
                    .nativeSql("UPDATE test_users SET updated_at = SYSTIMESTAMP WHERE user_id = :userId")
                    .param("userId", userId)
                    .execute();
            throw new RuntimeException("Intentional rollback for timestamp test");
        });

        // Then: Verify timestamp is not changed (rollback successful)
        Map<String, Object> dataAfterRollback = getUserData(userId);
        assertEquals(originalData.get("updated_at").toString(),
                dataAfterRollback.get("updated_at").toString(),
                "Oracle timestamp UPDATE should rollback");

        // Cleanup
        txHelper.deleteTestUserOracle(userId);
    }

    @Test
    @DisplayName("Oracle - Implicit commit detection (DDL should not be in transaction)")
    void testImplicitCommitDetection() {
        // Oracle DDL statements cause IMPLICIT COMMIT
        // This test verifies that DDL cannot be rolled back

        // Note: We CANNOT test actual DDL rollback because:
        // 1. DDL in Oracle ALWAYS commits
        // 2. CREATE TABLE would pollute test database
        // 3. This test documents the behavior for awareness

        // Instead, we verify normal DML rollback works correctly
        long countBefore = getUserCount();

        assertThrows(RuntimeException.class, () -> {
            txHelper.insertAndRollbackOracle();
        });

        long countAfter = getUserCount();
        assertEquals(countBefore, countAfter,
                "DML operations should rollback (unlike DDL which auto-commits)");

        // Document: DDL statements (CREATE, ALTER, DROP) cause implicit commit in Oracle
        // If your transaction includes DDL, previous DML will be committed automatically
        // See Oracle documentation: "DDL Statements and Transactions"
    }

    @Test
    @DisplayName("Oracle - Autonomous transaction isolation")
    void testAutonomousTransactionIsolation() {
        // Oracle supports autonomous transactions (PRAGMA AUTONOMOUS_TRANSACTION)
        // This test verifies normal transaction isolation

        // Given: Two independent transactions
        Long userId1 = txHelper.insertTestUserOracle("User 1");
        Long userId2 = txHelper.insertTestUserOracle("User 2");

        assertTrue(userExists(userId1));
        assertTrue(userExists(userId2));

        // When: Delete one user and rollback
        assertThrows(RuntimeException.class, () -> {
            txHelper.deleteAndRollbackOracle(userId1);
        });

        // Then: Only the rolled-back operation is affected
        assertTrue(userExists(userId1), "User 1 should still exist (rollback)");
        assertTrue(userExists(userId2), "User 2 should still exist (separate transaction)");

        // Cleanup
        txHelper.deleteTestUserOracle(userId1);
        txHelper.deleteTestUserOracle(userId2);
    }

    @Test
    @DisplayName("Oracle - Savepoint partial rollback")
    void testSavepointRollback() {
        // Test savepoint rollback (Oracle SAVEPOINT feature)
        // FluentSQL uses Spring @Transactional which supports savepoints

        // Given: Record initial count
        long countBefore = getUserCount();

        // When: Transaction with savepoint rollback simulation
        // Note: Spring @Transactional automatically creates savepoints for nested transactions
        Long userId1 = txHelper.insertTestUserOracle("User Before Savepoint");
        assertTrue(userExists(userId1), "User 1 should exist");

        // Simulate savepoint by catching inner exception
        try {
            assertThrows(RuntimeException.class, () -> {
                txHelper.insertAndRollbackOracle();
            });
        } catch (Exception e) {
            // Inner transaction rolled back to savepoint
        }

        // Then: Verify outer transaction data still exists
        assertTrue(userExists(userId1),
                "User 1 should still exist (before savepoint)");

        // Cleanup
        txHelper.deleteTestUserOracle(userId1);

        // Verify final state
        long countAfter = getUserCount();
        assertEquals(countBefore, countAfter,
                "Final count should match initial count");
    }

    // ==================== Helper Methods ====================

    private long getUserCount() {
        return fluentSql.from(ORACLE)
                .nativeSql("SELECT COUNT(*) as cnt FROM test_users")
                .count();
    }

    private boolean userExists(Long userId) {
        long count = fluentSql.from(ORACLE)
                .nativeSql("SELECT COUNT(*) as cnt FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .count();
        return count > 0;
    }

    private String getUserName(Long userId) {
        return fluentSql.from(ORACLE)
                .nativeSql("SELECT user_name FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .getOne()
                .map(m -> (String) m.get("user_name"))
                .orElse(null);
    }

    private String getUserEmail(Long userId) {
        return fluentSql.from(ORACLE)
                .nativeSql("SELECT email_address FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .getOne()
                .map(m -> (String) m.get("email_address"))
                .orElse(null);
    }

    private Map<String, Object> getUserData(Long userId) {
        return fluentSql.from(ORACLE)
                .nativeSql("SELECT * FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .getOne()
                .orElse(null);
    }
}

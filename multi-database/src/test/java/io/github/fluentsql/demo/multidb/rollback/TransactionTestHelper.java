package io.github.fluentsql.demo.multidb.rollback;

import io.github.audichuang.fluentsql.FluentSql;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Transaction Test Helper
 *
 * Provides explicit transaction methods for testing rollback behavior.
 * Each method uses explicit transaction manager for independent transaction control.
 */
@Component
@RequiredArgsConstructor
public class TransactionTestHelper {

    private final FluentSql fluentSql;
    private static final AtomicLong testIdCounter = new AtomicLong(9000);

    // ============ PostgreSQL Transaction Methods ============

    @Transactional("transactionManagerPostgresqlAi")
    public void insertAndRollbackPostgresql() {
        long testId = testIdCounter.incrementAndGet();
        fluentSql.from("postgresql-ai")
            .nativeSql("INSERT INTO users (user_id, user_name, email, age, is_active, created_at, updated_at) " +
                      "VALUES (:userId, :userName, :email, :age, :isActive, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
            .param("userId", testId)
            .param("userName", "Test User " + testId)
            .param("email", "test" + testId + "@example.com")
            .param("age", 30)
            .param("isActive", true)
            .execute();
        throw new RuntimeException("Intentional rollback for PostgreSQL INSERT test");
    }

    @Transactional("transactionManagerPostgresqlAi")
    public void updateAndRollbackPostgresql(Long userId) {
        fluentSql.from("postgresql-ai")
            .nativeSql("UPDATE users SET user_name = :userName, updated_at = CURRENT_TIMESTAMP WHERE user_id = :userId")
            .param("userName", "Updated User - Should Rollback")
            .param("userId", userId)
            .execute();
        throw new RuntimeException("Intentional rollback for PostgreSQL UPDATE test");
    }

    @Transactional("transactionManagerPostgresqlAi")
    public void deleteAndRollbackPostgresql(Long userId) {
        fluentSql.from("postgresql-ai")
            .nativeSql("DELETE FROM users WHERE user_id = :userId")
            .param("userId", userId)
            .execute();
        throw new RuntimeException("Intentional rollback for PostgreSQL DELETE test");
    }

    @Transactional("transactionManagerPostgresqlAi")
    public void bulkInsertAndRollbackPostgresql(int count) {
        long startId = testIdCounter.addAndGet(count);
        for (int i = 0; i < count; i++) {
            long testId = startId + i;
            fluentSql.from("postgresql-ai")
                .nativeSql("INSERT INTO users (user_id, user_name, email, age, is_active, created_at, updated_at) " +
                          "VALUES (:userId, :userName, :email, :age, :isActive, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
                .param("userId", testId)
                .param("userName", "Bulk User " + testId)
                .param("email", "bulk" + testId + "@example.com")
                .param("age", 25)
                .param("isActive", true)
                .execute();
        }
        throw new RuntimeException("Intentional rollback for PostgreSQL BULK INSERT test");
    }

    @Transactional(value = "transactionManagerPostgresqlAi", propagation = Propagation.REQUIRES_NEW)
    public void nestedInsertAndRollbackPostgresql() {
        long testId = testIdCounter.incrementAndGet();
        fluentSql.from("postgresql-ai")
            .nativeSql("INSERT INTO users (user_id, user_name, email, age, is_active, created_at, updated_at) " +
                      "VALUES (:userId, :userName, :email, :age, :isActive, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
            .param("userId", testId)
            .param("userName", "Nested User " + testId)
            .param("email", "nested" + testId + "@example.com")
            .param("age", 35)
            .param("isActive", true)
            .execute();
        throw new RuntimeException("Intentional rollback for PostgreSQL NESTED transaction test");
    }

    // ============ MySQL Transaction Methods ============

    @Transactional("transactionManagerMysqlMain")
    public void insertAndRollbackMysql() {
        long testId = testIdCounter.incrementAndGet();
        fluentSql.from("mysql-main")
            .nativeSql("INSERT INTO accounts (account_id, balance, account_type, user_id, created_at, updated_at) " +
                      "VALUES (:accountId, :balance, :accountType, :userId, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
            .param("accountId", testId)
            .param("balance", 1000.00)
            .param("accountType", "SAVINGS")
            .param("userId", 1L)
            .execute();
        throw new RuntimeException("Intentional rollback for MySQL INSERT test");
    }

    @Transactional("transactionManagerMysqlMain")
    public void updateAndRollbackMysql(Long accountId) {
        fluentSql.from("mysql-main")
            .nativeSql("UPDATE accounts SET balance = :balance, updated_at = CURRENT_TIMESTAMP WHERE account_id = :accountId")
            .param("balance", 9999.99)
            .param("accountId", accountId)
            .execute();
        throw new RuntimeException("Intentional rollback for MySQL UPDATE test");
    }

    @Transactional("transactionManagerMysqlMain")
    public void deleteAndRollbackMysql(Long accountId) {
        fluentSql.from("mysql-main")
            .nativeSql("DELETE FROM accounts WHERE account_id = :accountId")
            .param("accountId", accountId)
            .execute();
        throw new RuntimeException("Intentional rollback for MySQL DELETE test");
    }

    @Transactional("transactionManagerMysqlMain")
    public void bulkInsertAndRollbackMysql(int count) {
        long startId = testIdCounter.addAndGet(count);
        for (int i = 0; i < count; i++) {
            long testId = startId + i;
            fluentSql.from("mysql-main")
                .nativeSql("INSERT INTO accounts (account_id, balance, account_type, user_id, created_at, updated_at) " +
                          "VALUES (:accountId, :balance, :accountType, :userId, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
                .param("accountId", testId)
                .param("balance", 500.00)
                .param("accountType", "CHECKING")
                .param("userId", 1L)
                .execute();
        }
        throw new RuntimeException("Intentional rollback for MySQL BULK INSERT test");
    }

    @Transactional(value = "transactionManagerMysqlMain", propagation = Propagation.REQUIRES_NEW)
    public void nestedInsertAndRollbackMysql() {
        long testId = testIdCounter.incrementAndGet();
        fluentSql.from("mysql-main")
            .nativeSql("INSERT INTO accounts (account_id, balance, account_type, user_id, created_at, updated_at) " +
                      "VALUES (:accountId, :balance, :accountType, :userId, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
            .param("accountId", testId)
            .param("balance", 750.00)
            .param("accountType", "SAVINGS")
            .param("userId", 1L)
            .execute();
        throw new RuntimeException("Intentional rollback for MySQL NESTED transaction test");
    }

    // ============ SQL Server Transaction Methods ============

    @Transactional("transactionManagerMssql")
    public void insertAndRollbackMssql() {
        long testId = testIdCounter.incrementAndGet();
        fluentSql.from("mssql")
            .nativeSql("INSERT INTO transactions (user_id, account_id, amount, transaction_type, created_at) " +
                      "VALUES (:userId, :accountId, :amount, :transactionType, GETDATE())")
            .param("userId", 1L)
            .param("accountId", 1L)
            .param("amount", 500.00)
            .param("transactionType", "DEPOSIT")
            .execute();
        throw new RuntimeException("Intentional rollback for SQL Server INSERT test");
    }

    @Transactional("transactionManagerMssql")
    public void updateAndRollbackMssql(Long transactionId) {
        fluentSql.from("mssql")
            .nativeSql("UPDATE transactions SET amount = :amount WHERE transaction_id = :transactionId")
            .param("amount", 9999.99)
            .param("transactionId", transactionId)
            .execute();
        throw new RuntimeException("Intentional rollback for SQL Server UPDATE test");
    }

    @Transactional("transactionManagerMssql")
    public void deleteAndRollbackMssql(Long transactionId) {
        fluentSql.from("mssql")
            .nativeSql("DELETE FROM transactions WHERE transaction_id = :transactionId")
            .param("transactionId", transactionId)
            .execute();
        throw new RuntimeException("Intentional rollback for SQL Server DELETE test");
    }

    @Transactional("transactionManagerMssql")
    public void bulkInsertAndRollbackMssql(int count) {
        for (int i = 0; i < count; i++) {
            fluentSql.from("mssql")
                .nativeSql("INSERT INTO transactions (user_id, account_id, amount, transaction_type, created_at) " +
                          "VALUES (:userId, :accountId, :amount, :transactionType, GETDATE())")
                .param("userId", 1L)
                .param("accountId", 1L)
                .param("amount", 100.00 + i)
                .param("transactionType", "TRANSFER")
                .execute();
        }
        throw new RuntimeException("Intentional rollback for SQL Server BULK INSERT test");
    }

    @Transactional(value = "transactionManagerMssql", propagation = Propagation.REQUIRES_NEW)
    public void nestedInsertAndRollbackMssql() {
        fluentSql.from("mssql")
            .nativeSql("INSERT INTO transactions (user_id, account_id, amount, transaction_type, created_at) " +
                      "VALUES (:userId, :accountId, :amount, :transactionType, GETDATE())")
            .param("userId", 1L)
            .param("accountId", 1L)
            .param("amount", 250.00)
            .param("transactionType", "WITHDRAWAL")
            .execute();
        throw new RuntimeException("Intentional rollback for SQL Server NESTED transaction test");
    }

    // ============ Oracle Transaction Methods ============

    @Transactional("transactionManagerOracle")
    public void insertAndRollbackOracle() {
        fluentSql.from("oracle")
            .nativeSql("INSERT INTO audit_log (operation, details, user_id, account_id, created_at) " +
                      "VALUES (:operation, :details, :userId, :accountId, CURRENT_TIMESTAMP)")
            .param("operation", "TEST_INSERT")
            .param("details", "This should be rolled back")
            .param("userId", 1L)
            .param("accountId", 1L)
            .execute();
        throw new RuntimeException("Intentional rollback for Oracle INSERT test");
    }

    @Transactional("transactionManagerOracle")
    public void deleteAndRollbackOracle(Long logId) {
        fluentSql.from("oracle")
            .nativeSql("DELETE FROM audit_log WHERE log_id = :logId")
            .param("logId", logId)
            .execute();
        throw new RuntimeException("Intentional rollback for Oracle DELETE test");
    }

    @Transactional("transactionManagerOracle")
    public void bulkInsertAndRollbackOracle(int count) {
        for (int i = 0; i < count; i++) {
            fluentSql.from("oracle")
                .nativeSql("INSERT INTO audit_log (operation, details, user_id, account_id, created_at) " +
                          "VALUES (:operation, :details, :userId, :accountId, CURRENT_TIMESTAMP)")
                .param("operation", "BULK_TEST_" + i)
                .param("details", "Bulk insert test " + i + " - should rollback")
                .param("userId", 1L)
                .param("accountId", 1L)
                .execute();
        }
        throw new RuntimeException("Intentional rollback for Oracle BULK INSERT test");
    }

    @Transactional(value = "transactionManagerOracle", propagation = Propagation.REQUIRES_NEW)
    public void nestedInsertAndRollbackOracle() {
        fluentSql.from("oracle")
            .nativeSql("INSERT INTO audit_log (operation, details, user_id, account_id, created_at) " +
                      "VALUES (:operation, :details, :userId, :accountId, CURRENT_TIMESTAMP)")
            .param("operation", "NESTED_TEST")
            .param("details", "Nested transaction test - should rollback")
            .param("userId", 1L)
            .param("accountId", 1L)
            .execute();
        throw new RuntimeException("Intentional rollback for Oracle NESTED transaction test");
    }
}

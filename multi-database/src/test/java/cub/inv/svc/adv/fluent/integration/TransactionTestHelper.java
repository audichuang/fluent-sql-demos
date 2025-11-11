package io.github.audichuang.fluentsql.integration;

import io.github.audichuang.fluentsql.FluentSql;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 事務測試輔助類 - 解決 @Transactional 自我調用問題
 *
 * 這個類作為獨立的 Spring Bean，確保 @Transactional 註解能夠通過 AOP 代理正常工作。
 * 當測試類調用這個 Bean 的方法時，會經過 Spring 代理，事務管理才能生效。
 */
@Component
public class TransactionTestHelper {

    @Autowired
    private FluentSql fluentSql;

    private static final String POSTGRESQL_AI = "postgresql-ai";
    private static final String MYSQL_MAIN = "mysql-main";
    private static final String MSSQL = "mssql";
    private static final String ORACLE = "oracle";

    // ==================== PostgreSQL AI ====================

    @Transactional("transactionManagerPostgresqlAi")
    public void insertAndRollbackPostgreSQL() {
        fluentSql.from(POSTGRESQL_AI)
                .nativeSql("INSERT INTO test_users (user_id, user_name, email_address, age_years, is_active, created_at, updated_at) " +
                          "VALUES (9001, 'Rollback Test PG', 'rollback-pg@test.com', 99, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
                .execute();
        throw new RuntimeException("Trigger rollback for PostgreSQL INSERT");
    }

    @Transactional("transactionManagerPostgresqlAi")
    public void updateAndRollbackPostgreSQL(Long userId) {
        fluentSql.from(POSTGRESQL_AI)
                .nativeSql("UPDATE test_users SET user_name = 'Updated Name PG', updated_at = CURRENT_TIMESTAMP WHERE user_id = :userId")
                .param("userId", userId)
                .execute();
        throw new RuntimeException("Trigger rollback for PostgreSQL UPDATE");
    }

    @Transactional("transactionManagerPostgresqlAi")
    public void deleteAndRollbackPostgreSQL(Long userId) {
        fluentSql.from(POSTGRESQL_AI)
                .nativeSql("DELETE FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .execute();
        throw new RuntimeException("Trigger rollback for PostgreSQL DELETE");
    }

    @Transactional("transactionManagerPostgresqlAi")
    public void insertTestUserPostgreSQL(Long userId, String userName) {
        fluentSql.from(POSTGRESQL_AI)
                .nativeSql("INSERT INTO test_users (user_id, user_name, email_address, age_years, is_active, created_at, updated_at) " +
                          "VALUES (:userId, :userName, :email, 25, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
                .param("userId", userId)
                .param("userName", userName)
                .param("email", "test-" + userId + "@test.com")
                .execute();
    }

    @Transactional("transactionManagerPostgresqlAi")
    public void deleteTestUserPostgreSQL(Long userId) {
        fluentSql.from(POSTGRESQL_AI)
                .nativeSql("DELETE FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .execute();
    }

    // ==================== MySQL ====================

    @Transactional("transactionManagerMysqlMain")
    public void insertAndRollbackMySQL() {
        fluentSql.from(MYSQL_MAIN)
                .nativeSql("INSERT INTO users (id, username, email, full_name, age, is_active, balance, created_at, updated_at) " +
                          "VALUES (9001, 'rollback-mysql', 'rollback-mysql@test.com', 'Rollback Test MySQL', 99, true, 0.0, NOW(), NOW())")
                .execute();
        throw new RuntimeException("Trigger rollback for MySQL INSERT");
    }

    @Transactional("transactionManagerMysqlMain")
    public void updateAndRollbackMySQL(Long userId) {
        fluentSql.from(MYSQL_MAIN)
                .nativeSql("UPDATE users SET username = 'updated-mysql', updated_at = NOW() WHERE id = :userId")
                .param("userId", userId)
                .execute();
        throw new RuntimeException("Trigger rollback for MySQL UPDATE");
    }

    @Transactional("transactionManagerMysqlMain")
    public void deleteAndRollbackMySQL(Long userId) {
        fluentSql.from(MYSQL_MAIN)
                .nativeSql("DELETE FROM users WHERE id = :userId")
                .param("userId", userId)
                .execute();
        throw new RuntimeException("Trigger rollback for MySQL DELETE");
    }

    @Transactional("transactionManagerMysqlMain")
    public void insertTestUserMySQL(Long userId, String userName) {
        fluentSql.from(MYSQL_MAIN)
                .nativeSql("INSERT INTO users (id, username, email, full_name, age, is_active, balance, created_at, updated_at) " +
                          "VALUES (:userId, :username, :email, :fullName, 25, true, 0.0, NOW(), NOW())")
                .param("userId", userId)
                .param("username", userName)
                .param("email", "test-" + userId + "@test.com")
                .param("fullName", userName)
                .execute();
    }

    @Transactional("transactionManagerMysqlMain")
    public void deleteTestUserMySQL(Long userId) {
        fluentSql.from(MYSQL_MAIN)
                .nativeSql("DELETE FROM users WHERE id = :userId")
                .param("userId", userId)
                .execute();
    }

    // ==================== SQL Server ====================

    @Transactional("transactionManagerMssql")
    public void insertAndRollbackMSSQL() {
        fluentSql.from(MSSQL)
                .nativeSql("INSERT INTO users (username, email, password_hash, created_at) " +
                          "VALUES ('rollback-mssql', 'rollback-mssql@test.com', 'hash', GETDATE())")
                .execute();
        throw new RuntimeException("Trigger rollback for SQL Server INSERT");
    }

    @Transactional("transactionManagerMssql")
    public void updateAndRollbackMSSQL(Long userId, String newName) {
        fluentSql.from(MSSQL)
                .nativeSql("UPDATE users SET username = :username, updated_at = GETDATE() WHERE id = :id")
                .param("username", newName)
                .param("id", userId)
                .execute();
        throw new RuntimeException("Trigger rollback for SQL Server UPDATE");
    }

    @Transactional("transactionManagerMssql")
    public void deleteAndRollbackMSSQL(Long userId) {
        fluentSql.from(MSSQL)
                .nativeSql("DELETE FROM users WHERE id = :id")
                .param("id", userId)
                .execute();
        throw new RuntimeException("Trigger rollback for SQL Server DELETE");
    }

    @Transactional("transactionManagerMssql")
    public void insertTestUserMSSQL(Long userId, String userName) {
        fluentSql.from(MSSQL)
                .nativeSql("INSERT INTO users (username, email, password_hash, created_at) " +
                          "VALUES (:username, :email, 'hash', GETDATE())")
                .param("username", userName)
                .param("email", "test-" + userId + "@test.com")
                .execute();
    }

    @Transactional("transactionManagerMssql")
    public Long insertTestUserMSSQLReturnId(String userName) {
        fluentSql.from(MSSQL)
                .nativeSql("INSERT INTO users (username, email, password_hash, created_at) " +
                          "VALUES (:username, :email, 'hash', GETDATE())")
                .param("username", userName)
                .param("email", userName + "@test.com")
                .execute();
        // Query to get the last inserted ID (transaction-scoped)
        return fluentSql.from(MSSQL)
                .nativeSql("SELECT CAST(SCOPE_IDENTITY() AS BIGINT) AS id")
                .as(Long.class)
                .getOne()
                .orElseThrow(() -> new RuntimeException("Failed to retrieve inserted ID"));
    }

    @Transactional("transactionManagerMssql")
    public void deleteTestUserMSSQL(Long userId) {
        fluentSql.from(MSSQL)
                .nativeSql("DELETE FROM users WHERE id = :id")
                .param("id", userId)
                .execute();
    }

    @Transactional("transactionManagerMssql")
    public void updateTestUserMSSQL(Long userId, String newUsername) {
        fluentSql.from(MSSQL)
                .nativeSql("UPDATE users SET username = :username, updated_at = GETDATE() WHERE id = :id")
                .param("username", newUsername)
                .param("id", userId)
                .execute();
    }

    @Transactional("transactionManagerMssql")
    public void bulkInsertAndRollbackMSSQL(int count) {
        // Build a single INSERT statement with multiple VALUES rows
        StringBuilder sqlBuilder = new StringBuilder("INSERT INTO users (username, email, password_hash, created_at) VALUES ");
        for (int i = 0; i < count; i++) {
            if (i > 0) sqlBuilder.append(", ");
            sqlBuilder.append("('Bulk User ").append(i).append("', 'bulk").append(i).append("@test.com', 'hash', GETDATE())");
        }

        fluentSql.from(MSSQL)
                .nativeSql(sqlBuilder.toString())
                .execute();

        throw new RuntimeException("Intentional rollback for SQL Server bulk INSERT");
    }

    // ==================== Oracle ====================

    @Transactional("transactionManagerOracle")
    public void insertAndRollbackOracle() {
        fluentSql.from(ORACLE)
                .nativeSql("INSERT INTO test_users (user_id, user_name, email_address, age_years, is_active, created_at, updated_at) " +
                          "VALUES (9001, 'Rollback Test Oracle', 'rollback-oracle@test.com', 99, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
                .execute();
        throw new RuntimeException("Intentional rollback for Oracle INSERT");
    }

    @Transactional("transactionManagerOracle")
    public void updateAndRollbackOracle(Long userId, String newName) {
        fluentSql.from(ORACLE)
                .nativeSql("UPDATE test_users SET user_name = :userName, updated_at = CURRENT_TIMESTAMP WHERE user_id = :userId")
                .param("userName", newName)
                .param("userId", userId)
                .execute();
        throw new RuntimeException("Intentional rollback for Oracle UPDATE");
    }

    @Transactional("transactionManagerOracle")
    public void deleteAndRollbackOracle(Long userId) {
        fluentSql.from(ORACLE)
                .nativeSql("DELETE FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .execute();
        throw new RuntimeException("Intentional rollback for Oracle DELETE");
    }

    @Transactional("transactionManagerOracle")
    public Long insertTestUserOracle(String userName) {
        Long userId = System.currentTimeMillis();
        fluentSql.from(ORACLE)
                .nativeSql("INSERT INTO test_users (user_id, user_name, email_address, age_years, is_active, created_at, updated_at) " +
                          "VALUES (:userId, :userName, :email, 25, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
                .param("userId", userId)
                .param("userName", userName)
                .param("email", userName + "@test.com")
                .execute();
        return userId;
    }

    @Transactional("transactionManagerOracle")
    public void deleteTestUserOracle(Long userId) {
        fluentSql.from(ORACLE)
                .nativeSql("DELETE FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .execute();
    }

    @Transactional("transactionManagerOracle")
    public void bulkInsertAndRollbackOracle(int count) {
        for (int i = 0; i < count; i++) {
            Long userId = 9100L + i;
            fluentSql.from(ORACLE)
                    .nativeSql("INSERT INTO test_users (user_id, user_name, email_address, age_years, is_active, created_at, updated_at) " +
                              "VALUES (:userId, :userName, :email, 30, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
                    .param("userId", userId)
                    .param("userName", "Bulk User " + i)
                    .param("email", "bulk" + i + "@test.com")
                    .execute();
        }
        throw new RuntimeException("Intentional rollback for Oracle bulk INSERT");
    }
}

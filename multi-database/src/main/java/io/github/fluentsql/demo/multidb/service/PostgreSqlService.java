package io.github.fluentsql.demo.multidb.service;

import io.github.audichuang.fluentsql.FluentSql;
import io.github.fluentsql.demo.multidb.config.TransactionManagerNames;
import io.github.fluentsql.demo.multidb.domain.User;
import io.github.fluentsql.demo.multidb.dto.UserRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * PostgreSQL Service
 *
 * All WRITE operations use explicit transaction manager: transactionManagerPostgresqlAi
 * This ensures rollback capability required by financial industry standards.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PostgreSqlService {

    private final FluentSql fluentSql;

    /**
     * READ operation - no transaction needed
     */
    public List<User> getAllUsers() {
        log.info("PostgreSQL: Getting all users");
        return fluentSql
                .from("postgresql-ai")
                .nativeSql("SELECT * FROM test_users ORDER BY user_id")
                .as(User.class)
                .getList();
    }

    /**
     * READ operation - no transaction needed
     */
    public Optional<User> getUserById(Long userId) {
        log.info("PostgreSQL: Getting user by ID: {}", userId);
        return fluentSql
                .from("postgresql-ai")
                .nativeSql("SELECT * FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .as(User.class)
                .getOne();
    }

    /**
     * WRITE operation with EXPLICIT transaction manager
     * Ensures independent transaction with rollback guarantee
     */
    @Transactional(TransactionManagerNames.POSTGRESQL_AI)
    public void createUser(UserRequest request) {
        log.info("PostgreSQL: Creating user: {}", request.getUserName());
        fluentSql
                .from("postgresql-ai")
                .nativeSql("""
                    INSERT INTO test_users (user_id, user_name, email, age, is_active, created_at, updated_at)
                    VALUES (:userId, :userName, :email, :age, :isActive, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """)
                .param("userId", request.getUserId())
                .param("userName", request.getUserName())
                .param("email", request.getEmail())
                .param("age", request.getAge())
                .param("isActive", request.getIsActive() != null ? request.getIsActive() : true)
                .execute();
    }

    /**
     * WRITE operation with EXPLICIT transaction manager
     */
    @Transactional(TransactionManagerNames.POSTGRESQL_AI)
    public void updateUser(Long userId, UserRequest request) {
        log.info("PostgreSQL: Updating user ID: {}", userId);
        fluentSql
                .from("postgresql-ai")
                .nativeSql("""
                    UPDATE test_users
                    SET user_name = :userName,
                        email = :email,
                        age = :age,
                        is_active = :isActive,
                        updated_at = CURRENT_TIMESTAMP
                    WHERE user_id = :userId
                    """)
                .param("userId", userId)
                .param("userName", request.getUserName())
                .param("email", request.getEmail())
                .param("age", request.getAge())
                .param("isActive", request.getIsActive())
                .execute();
    }

    /**
     * WRITE operation with EXPLICIT transaction manager
     */
    @Transactional(TransactionManagerNames.POSTGRESQL_AI)
    public void deleteUser(Long userId) {
        log.info("PostgreSQL: Deleting user ID: {}", userId);
        fluentSql
                .from("postgresql-ai")
                .nativeSql("DELETE FROM test_users WHERE user_id = :userId")
                .param("userId", userId)
                .execute();
    }

    /**
     * Health check - simple query
     */
    public long countUsers() {
        return fluentSql
                .from("postgresql-ai")
                .nativeSql("SELECT COUNT(*) FROM test_users")
                .count();
    }
}

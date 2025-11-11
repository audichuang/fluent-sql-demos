package io.github.fluentsql.demo.multidb.service;

import io.github.audichuang.fluentsql.FluentSql;
import io.github.fluentsql.demo.multidb.config.TransactionManagerNames;
import io.github.fluentsql.demo.multidb.domain.Account;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * MySQL Service
 *
 * All WRITE operations use explicit transaction manager: transactionManagerMysqlMain
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MySqlService {

    private final FluentSql fluentSql;

    /**
     * READ operation - no transaction needed
     */
    public List<Account> getAllAccounts() {
        log.info("MySQL: Getting all accounts");
        return fluentSql
                .from("mysql-main")
                .nativeSql("SELECT * FROM accounts ORDER BY account_id")
                .as(Account.class)
                .getList();
    }

    /**
     * READ operation - no transaction needed
     */
    public Optional<Account> getAccountById(Long accountId) {
        log.info("MySQL: Getting account by ID: {}", accountId);
        return fluentSql
                .from("mysql-main")
                .nativeSql("SELECT * FROM accounts WHERE account_id = :accountId")
                .param("accountId", accountId)
                .as(Account.class)
                .getOne();
    }

    /**
     * WRITE operation with EXPLICIT transaction manager
     */
    @Transactional(TransactionManagerNames.MYSQL_MAIN)
    public void createAccount(Account account) {
        log.info("MySQL: Creating account: {}", account.getAccountNumber());
        fluentSql
                .from("mysql-main")
                .nativeSql("""
                    INSERT INTO accounts (account_id, user_id, account_number, balance, account_type, is_active, created_at, updated_at)
                    VALUES (:accountId, :userId, :accountNumber, :balance, :accountType, :isActive, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """)
                .param("accountId", account.getAccountId())
                .param("userId", account.getUserId())
                .param("accountNumber", account.getAccountNumber())
                .param("balance", account.getBalance())
                .param("accountType", account.getAccountType())
                .param("isActive", account.getIsActive() != null ? account.getIsActive() : true)
                .execute();
    }

    /**
     * WRITE operation with EXPLICIT transaction manager
     */
    @Transactional(TransactionManagerNames.MYSQL_MAIN)
    public void updateAccount(Long accountId, Account account) {
        log.info("MySQL: Updating account ID: {}", accountId);
        fluentSql
                .from("mysql-main")
                .nativeSql("""
                    UPDATE accounts
                    SET account_number = :accountNumber,
                        balance = :balance,
                        account_type = :accountType,
                        is_active = :isActive,
                        updated_at = CURRENT_TIMESTAMP
                    WHERE account_id = :accountId
                    """)
                .param("accountId", accountId)
                .param("accountNumber", account.getAccountNumber())
                .param("balance", account.getBalance())
                .param("accountType", account.getAccountType())
                .param("isActive", account.getIsActive())
                .execute();
    }

    /**
     * WRITE operation with EXPLICIT transaction manager
     */
    @Transactional(TransactionManagerNames.MYSQL_MAIN)
    public void deleteAccount(Long accountId) {
        log.info("MySQL: Deleting account ID: {}", accountId);
        fluentSql
                .from("mysql-main")
                .nativeSql("DELETE FROM accounts WHERE account_id = :accountId")
                .param("accountId", accountId)
                .execute();
    }

    /**
     * Health check
     */
    public long countAccounts() {
        return fluentSql
                .from("mysql-main")
                .nativeSql("SELECT COUNT(*) FROM accounts")
                .count();
    }
}

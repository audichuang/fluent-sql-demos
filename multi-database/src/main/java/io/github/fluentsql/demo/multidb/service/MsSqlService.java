package io.github.fluentsql.demo.multidb.service;

import io.github.audichuang.fluentsql.FluentSql;
import io.github.fluentsql.demo.multidb.config.TransactionManagerNames;
import io.github.fluentsql.demo.multidb.domain.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * SQL Server Service
 *
 * All WRITE operations use explicit transaction manager: transactionManagerMssql
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MsSqlService {

    private final FluentSql fluentSql;

    /**
     * READ operation - no transaction needed
     */
    public List<Transaction> getAllTransactions() {
        log.info("MSSQL: Getting all transactions");
        return fluentSql
                .from("mssql")
                .nativeSql("SELECT * FROM transactions ORDER BY transaction_id")
                .as(Transaction.class)
                .getList();
    }

    /**
     * READ operation - no transaction needed
     */
    public Optional<Transaction> getTransactionById(Long transactionId) {
        log.info("MSSQL: Getting transaction by ID: {}", transactionId);
        return fluentSql
                .from("mssql")
                .nativeSql("SELECT * FROM transactions WHERE transaction_id = :transactionId")
                .param("transactionId", transactionId)
                .as(Transaction.class)
                .getOne();
    }

    /**
     * WRITE operation with EXPLICIT transaction manager
     * This is critical for financial transactions - ensures rollback capability
     */
    @Transactional(TransactionManagerNames.MSSQL)
    public void createTransaction(Transaction transaction) {
        log.info("MSSQL: Creating transaction for user ID: {}", transaction.getUserId());
        fluentSql
                .from("mssql")
                .nativeSql("""
                    INSERT INTO transactions (transaction_id, user_id, account_id, amount, transaction_type, status, description, created_at)
                    VALUES (:transactionId, :userId, :accountId, :amount, :transactionType, :status, :description, CURRENT_TIMESTAMP)
                    """)
                .param("transactionId", transaction.getTransactionId())
                .param("userId", transaction.getUserId())
                .param("accountId", transaction.getAccountId())
                .param("amount", transaction.getAmount())
                .param("transactionType", transaction.getTransactionType())
                .param("status", transaction.getStatus())
                .param("description", transaction.getDescription())
                .execute();
    }

    /**
     * WRITE operation with EXPLICIT transaction manager
     */
    @Transactional(TransactionManagerNames.MSSQL)
    public void updateTransaction(Long transactionId, Transaction transaction) {
        log.info("MSSQL: Updating transaction ID: {}", transactionId);
        fluentSql
                .from("mssql")
                .nativeSql("""
                    UPDATE transactions
                    SET status = :status,
                        description = :description
                    WHERE transaction_id = :transactionId
                    """)
                .param("transactionId", transactionId)
                .param("status", transaction.getStatus())
                .param("description", transaction.getDescription())
                .execute();
    }

    /**
     * WRITE operation with EXPLICIT transaction manager
     */
    @Transactional(TransactionManagerNames.MSSQL)
    public void deleteTransaction(Long transactionId) {
        log.info("MSSQL: Deleting transaction ID: {}", transactionId);
        fluentSql
                .from("mssql")
                .nativeSql("DELETE FROM transactions WHERE transaction_id = :transactionId")
                .param("transactionId", transactionId)
                .execute();
    }

    /**
     * Health check
     */
    public long countTransactions() {
        return fluentSql
                .from("mssql")
                .nativeSql("SELECT COUNT(*) FROM transactions")
                .count();
    }
}

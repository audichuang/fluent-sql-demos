package io.github.fluentsql.demo.multidb.service;

import io.github.fluentsql.demo.multidb.domain.Account;
import io.github.fluentsql.demo.multidb.domain.Transaction;
import io.github.fluentsql.demo.multidb.domain.User;
import io.github.fluentsql.demo.multidb.dto.FinancialTransactionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Financial Transaction Service
 *
 * CRITICAL: This is a COORDINATOR service with NO @Transactional annotation.
 * Demonstrates the financial industry pattern: READ-READ-WRITE
 *
 * Pattern:
 * 1. READ from PostgreSQL (user data) - no transaction
 * 2. READ from MySQL (account data) - no transaction
 * 3. WRITE to SQL Server (transaction record) - independent transaction with rollback guarantee
 *
 * Why NO @Transactional on coordinator?
 * - Allows each database operation to have independent transaction boundaries
 * - WRITE operation has explicit @Transactional for rollback capability
 * - READ operations don't need transactions
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FinancialTransactionService {

    private final PostgreSqlService postgreSqlService;
    private final MySqlService mySqlService;
    private final MsSqlService msSqlService;

    /**
     * Process financial transaction: READ-READ-WRITE pattern
     *
     * NO @Transactional here - this is the coordinator method
     */
    public Transaction processFinancialTransaction(FinancialTransactionRequest request) {
        log.info("=== Processing Financial Transaction ===");
        log.info("User ID: {}, Account ID: {}, Amount: {}",
                request.getUserId(), request.getAccountId(), request.getAmount());

        // 1. READ from PostgreSQL - Get user information
        log.info("Step 1: Reading user from PostgreSQL");
        User user = postgreSqlService.getUserById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found: " + request.getUserId()));
        log.info("User found: {}", user.getUserName());

        // 2. READ from MySQL - Get account information
        log.info("Step 2: Reading account from MySQL");
        Account account = mySqlService.getAccountById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found: " + request.getAccountId()));
        log.info("Account found: {}, Balance: {}", account.getAccountNumber(), account.getBalance());

        // Validate account belongs to user
        if (!account.getUserId().equals(user.getUserId())) {
            throw new RuntimeException("Account does not belong to user");
        }

        // Validate sufficient balance
        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // 3. WRITE to SQL Server - Create transaction record
        // This method has @Transactional("transactionManagerMssql") for rollback guarantee
        log.info("Step 3: Writing transaction to SQL Server");
        Transaction transaction = new Transaction();
        transaction.setTransactionId(System.currentTimeMillis()); // Simple ID generation
        transaction.setUserId(user.getUserId());
        transaction.setAccountId(account.getAccountId());
        transaction.setAmount(request.getAmount());
        transaction.setTransactionType("DEBIT");
        transaction.setStatus("COMPLETED");
        transaction.setDescription(request.getDescription() != null ? request.getDescription() : "Financial transaction");
        transaction.setCreatedAt(LocalDateTime.now());

        msSqlService.createTransaction(transaction);
        log.info("Transaction created successfully: ID={}", transaction.getTransactionId());

        log.info("=== Financial Transaction Completed Successfully ===");
        return transaction;
    }
}

package io.github.fluentsql.demo.multidb.controller;

import io.github.fluentsql.demo.multidb.domain.Transaction;
import io.github.fluentsql.demo.multidb.dto.ApiResponse;
import io.github.fluentsql.demo.multidb.dto.FinancialTransactionRequest;
import io.github.fluentsql.demo.multidb.service.FinancialTransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Financial Transaction Controller
 *
 * Demonstrates the financial industry pattern: READ-READ-WRITE
 *
 * Flow:
 * 1. READ user from PostgreSQL
 * 2. READ account from MySQL
 * 3. WRITE transaction to SQL Server (with independent transaction and rollback guarantee)
 */
@RestController
@RequestMapping("/api/financial")
@RequiredArgsConstructor
@Slf4j
public class FinancialTransactionController {

    private final FinancialTransactionService financialTransactionService;

    /**
     * Process financial transaction
     *
     * This endpoint demonstrates cross-database operations with independent transaction management.
     *
     * Example request:
     * POST /api/financial/process-transaction
     * {
     *   "userId": 1,
     *   "accountId": 1,
     *   "amount": 1000.00,
     *   "description": "Payment for invoice #12345"
     * }
     */
    @PostMapping("/process-transaction")
    public ApiResponse<Transaction> processTransaction(@RequestBody FinancialTransactionRequest request) {
        log.info("POST /api/financial/process-transaction - Processing financial transaction");
        log.info("Request: userId={}, accountId={}, amount={}",
                request.getUserId(), request.getAccountId(), request.getAmount());

        try {
            Transaction transaction = financialTransactionService.processFinancialTransaction(request);
            return ApiResponse.success(transaction, "Financial transaction processed successfully");
        } catch (Exception e) {
            log.error("Failed to process financial transaction", e);
            return ApiResponse.error("Failed to process transaction: " + e.getMessage());
        }
    }
}

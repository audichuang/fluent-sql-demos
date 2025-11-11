package io.github.fluentsql.demo.multidb.controller;

import io.github.fluentsql.demo.multidb.domain.Transaction;
import io.github.fluentsql.demo.multidb.dto.ApiResponse;
import io.github.fluentsql.demo.multidb.service.MsSqlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * SQL Server Controller
 *
 * Demonstrates CRUD operations on SQL Server database
 */
@RestController
@RequestMapping("/api/mssql/transactions")
@RequiredArgsConstructor
@Slf4j
public class MsSqlController {

    private final MsSqlService msSqlService;

    @GetMapping
    public ApiResponse<List<Transaction>> getAllTransactions() {
        log.info("GET /api/mssql/transactions - Get all transactions");
        List<Transaction> transactions = msSqlService.getAllTransactions();
        return ApiResponse.success(transactions);
    }

    @GetMapping("/{transactionId}")
    public ApiResponse<Transaction> getTransactionById(@PathVariable Long transactionId) {
        log.info("GET /api/mssql/transactions/{} - Get transaction by ID", transactionId);
        Transaction transaction = msSqlService.getTransactionById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + transactionId));
        return ApiResponse.success(transaction);
    }

    @PostMapping
    public ApiResponse<String> createTransaction(@RequestBody Transaction transaction) {
        log.info("POST /api/mssql/transactions - Create transaction");
        msSqlService.createTransaction(transaction);
        return ApiResponse.success("Transaction created successfully");
    }

    @PutMapping("/{transactionId}")
    public ApiResponse<String> updateTransaction(@PathVariable Long transactionId, @RequestBody Transaction transaction) {
        log.info("PUT /api/mssql/transactions/{} - Update transaction", transactionId);
        msSqlService.updateTransaction(transactionId, transaction);
        return ApiResponse.success("Transaction updated successfully");
    }

    @DeleteMapping("/{transactionId}")
    public ApiResponse<String> deleteTransaction(@PathVariable Long transactionId) {
        log.info("DELETE /api/mssql/transactions/{} - Delete transaction", transactionId);
        msSqlService.deleteTransaction(transactionId);
        return ApiResponse.success("Transaction deleted successfully");
    }
}

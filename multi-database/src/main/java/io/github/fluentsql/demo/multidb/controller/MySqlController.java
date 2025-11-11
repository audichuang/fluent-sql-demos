package io.github.fluentsql.demo.multidb.controller;

import io.github.fluentsql.demo.multidb.domain.Account;
import io.github.fluentsql.demo.multidb.dto.ApiResponse;
import io.github.fluentsql.demo.multidb.service.MySqlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MySQL Controller
 *
 * Demonstrates CRUD operations on MySQL database
 */
@RestController
@RequestMapping("/api/mysql/accounts")
@RequiredArgsConstructor
@Slf4j
public class MySqlController {

    private final MySqlService mySqlService;

    @GetMapping
    public ApiResponse<List<Account>> getAllAccounts() {
        log.info("GET /api/mysql/accounts - Get all accounts");
        List<Account> accounts = mySqlService.getAllAccounts();
        return ApiResponse.success(accounts);
    }

    @GetMapping("/{accountId}")
    public ApiResponse<Account> getAccountById(@PathVariable Long accountId) {
        log.info("GET /api/mysql/accounts/{} - Get account by ID", accountId);
        Account account = mySqlService.getAccountById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountId));
        return ApiResponse.success(account);
    }

    @PostMapping
    public ApiResponse<String> createAccount(@RequestBody Account account) {
        log.info("POST /api/mysql/accounts - Create account: {}", account.getAccountNumber());
        mySqlService.createAccount(account);
        return ApiResponse.success("Account created successfully");
    }

    @PutMapping("/{accountId}")
    public ApiResponse<String> updateAccount(@PathVariable Long accountId, @RequestBody Account account) {
        log.info("PUT /api/mysql/accounts/{} - Update account", accountId);
        mySqlService.updateAccount(accountId, account);
        return ApiResponse.success("Account updated successfully");
    }

    @DeleteMapping("/{accountId}")
    public ApiResponse<String> deleteAccount(@PathVariable Long accountId) {
        log.info("DELETE /api/mysql/accounts/{} - Delete account", accountId);
        mySqlService.deleteAccount(accountId);
        return ApiResponse.success("Account deleted successfully");
    }
}

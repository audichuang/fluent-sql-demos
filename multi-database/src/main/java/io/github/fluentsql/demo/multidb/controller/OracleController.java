package io.github.fluentsql.demo.multidb.controller;

import io.github.fluentsql.demo.multidb.domain.AuditLog;
import io.github.fluentsql.demo.multidb.dto.ApiResponse;
import io.github.fluentsql.demo.multidb.service.OracleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Oracle Controller
 *
 * REST endpoints for Oracle database operations.
 * Demonstrates CRUD operations with independent transaction management.
 */
@RestController
@RequestMapping("/api/oracle")
@RequiredArgsConstructor
@Slf4j
public class OracleController {

    private final OracleService oracleService;

    /**
     * Get all audit logs from Oracle
     */
    @GetMapping("/audit-logs")
    public ApiResponse<List<AuditLog>> getAllAuditLogs() {
        log.info("GET /api/oracle/audit-logs - Finding all audit logs");
        List<AuditLog> logs = oracleService.findAllAuditLogs();
        return ApiResponse.success(logs, "Found " + logs.size() + " audit logs from Oracle");
    }

    /**
     * Get audit log by ID from Oracle
     */
    @GetMapping("/audit-logs/{id}")
    public ApiResponse<AuditLog> getAuditLogById(@PathVariable Long id) {
        log.info("GET /api/oracle/audit-logs/{} - Finding audit log by ID", id);
        AuditLog log = oracleService.findAuditLogById(id);
        return ApiResponse.success(log, "Found audit log from Oracle");
    }

    /**
     * Create audit log in Oracle
     * Uses @Transactional("transactionManagerOracle") in service layer
     */
    @PostMapping("/audit-logs")
    public ApiResponse<String> createAuditLog(@RequestBody Map<String, Object> request) {
        String operation = (String) request.get("operation");
        String details = (String) request.get("details");
        Long userId = request.get("userId") != null ? ((Number) request.get("userId")).longValue() : null;
        Long accountId = request.get("accountId") != null ? ((Number) request.get("accountId")).longValue() : null;

        log.info("POST /api/oracle/audit-logs - Creating audit log: operation={}", operation);
        oracleService.createAuditLog(operation, details, userId, accountId);
        return ApiResponse.success("Audit log created successfully in Oracle");
    }

    /**
     * Delete audit log from Oracle
     * Uses @Transactional("transactionManagerOracle") in service layer
     */
    @DeleteMapping("/audit-logs/{id}")
    public ApiResponse<String> deleteAuditLog(@PathVariable Long id) {
        log.info("DELETE /api/oracle/audit-logs/{} - Deleting audit log", id);
        oracleService.deleteAuditLog(id);
        return ApiResponse.success("Audit log deleted successfully from Oracle");
    }

    /**
     * Count audit logs in Oracle
     */
    @GetMapping("/audit-logs/count")
    public ApiResponse<Long> countAuditLogs() {
        log.info("GET /api/oracle/audit-logs/count - Counting audit logs");
        long count = oracleService.countAuditLogs();
        return ApiResponse.success(count, "Total audit logs in Oracle: " + count);
    }
}

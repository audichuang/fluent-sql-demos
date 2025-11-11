package io.github.fluentsql.demo.multidb.controller;

import io.github.fluentsql.demo.multidb.dto.ApiResponse;
import io.github.fluentsql.demo.multidb.service.MsSqlService;
import io.github.fluentsql.demo.multidb.service.MySqlService;
import io.github.fluentsql.demo.multidb.service.PostgreSqlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Health Check Controller
 *
 * Tests connectivity to all 4 databases
 */
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Slf4j
public class HealthController {

    private final PostgreSqlService postgreSqlService;
    private final MySqlService mySqlService;
    private final MsSqlService msSqlService;

    @GetMapping
    public ApiResponse<Map<String, Object>> healthCheck() {
        log.info("Health check requested");
        Map<String, Object> health = new HashMap<>();

        try {
            long pgCount = postgreSqlService.countUsers();
            health.put("postgresql", Map.of("status", "UP", "userCount", pgCount));
        } catch (Exception e) {
            health.put("postgresql", Map.of("status", "DOWN", "error", e.getMessage()));
        }

        try {
            long mysqlCount = mySqlService.countAccounts();
            health.put("mysql", Map.of("status", "UP", "accountCount", mysqlCount));
        } catch (Exception e) {
            health.put("mysql", Map.of("status", "DOWN", "error", e.getMessage()));
        }

        try {
            long mssqlCount = msSqlService.countTransactions();
            health.put("mssql", Map.of("status", "UP", "transactionCount", mssqlCount));
        } catch (Exception e) {
            health.put("mssql", Map.of("status", "DOWN", "error", e.getMessage()));
        }

        // TODO: Add Oracle health check when Oracle service is implemented

        return ApiResponse.success(health, "Health check completed");
    }
}

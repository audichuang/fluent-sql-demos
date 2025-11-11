package io.github.fluentsql.demo.multidb.service;

import io.github.audichuang.fluentsql.FluentSql;
import io.github.fluentsql.demo.multidb.domain.AuditLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Oracle Service
 *
 * Service layer for Oracle database operations with explicit transaction management.
 * Uses @Transactional("transactionManagerOracle") for all write operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OracleService {

    private final FluentSql fluentSql;

    /**
     * Find all audit logs from Oracle
     */
    @Transactional(value = "transactionManagerOracle", readOnly = true)
    public List<AuditLog> findAllAuditLogs() {
        log.info("Finding all audit logs from Oracle");
        return fluentSql.from("oracle")
            .sqlFile("oracle/findAllAuditLogs")
            .as(AuditLog.class)
            .getList();
    }

    /**
     * Find audit log by ID from Oracle
     */
    @Transactional(value = "transactionManagerOracle", readOnly = true)
    public AuditLog findAuditLogById(Long logId) {
        log.info("Finding audit log by ID: {} from Oracle", logId);
        return fluentSql.from("oracle")
            .sqlFile("oracle/findAuditLogById")
            .param("logId", logId)
            .as(AuditLog.class)
            .getOne()
            .orElseThrow(() -> new RuntimeException("Audit log not found: " + logId));
    }

    /**
     * Create audit log in Oracle
     * Uses explicit transaction manager for rollback guarantee
     */
    @Transactional("transactionManagerOracle")
    public void createAuditLog(String operation, String details, Long userId, Long accountId) {
        log.info("Creating audit log in Oracle: operation={}, userId={}, accountId={}", operation, userId, accountId);
        fluentSql.from("oracle")
            .sqlFile("oracle/createAuditLog")
            .param("operation", operation)
            .param("details", details)
            .param("userId", userId)
            .param("accountId", accountId)
            .execute();
    }

    /**
     * Delete audit log from Oracle
     * Uses explicit transaction manager for rollback guarantee
     */
    @Transactional("transactionManagerOracle")
    public void deleteAuditLog(Long logId) {
        log.info("Deleting audit log from Oracle: {}", logId);
        fluentSql.from("oracle")
            .sqlFile("oracle/deleteAuditLog")
            .param("logId", logId)
            .execute();
    }

    /**
     * Count audit logs in Oracle
     */
    @Transactional(value = "transactionManagerOracle", readOnly = true)
    public long countAuditLogs() {
        return fluentSql.from("oracle")
            .sqlFile("oracle/countAuditLogs")
            .count();
    }
}

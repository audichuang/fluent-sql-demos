package com.example.controller;

import com.example.entity.User;
import com.example.entity.Product;
import com.example.service.FluentSqlTestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * FluentSQL 測試控制器
 * 提供 REST API 來測試 FluentSQL 框架的各種功能
 */
@Slf4j
@RestController
@RequestMapping("/api/fluent-sql-test")
public class FluentSqlTestController {

    @Autowired
    private FluentSqlTestService testService;

    /**
     * 測試基本查詢 - 查詢活躍用戶
     */
    @GetMapping("/users/active")
    public ResponseEntity<List<User>> findActiveUsers() {
        try {
            List<User> users = testService.findActiveUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("查詢活躍用戶失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試動態條件查詢
     */
    @GetMapping("/users/search")
    public ResponseEntity<List<User>> findUsersByConditions(
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String usernamePattern) {
        try {
            List<User> users = testService.findUsersByConditions(isActive, minAge, maxAge, usernamePattern);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("動態條件查詢用戶失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試單筆查詢
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<User> findUserById(@PathVariable Long userId) {
        try {
            Optional<User> user = testService.findUserById(userId);
            return user.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("查詢用戶失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試原生 SQL 查詢
     */
    @GetMapping("/users/native")
    public ResponseEntity<List<Map<String, Object>>> findUsersWithNativeSQL(
            @RequestParam(required = false) Integer minAge) {
        try {
            List<Map<String, Object>> users = testService.findUsersWithNativeSQL(minAge);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("原生 SQL 查詢失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試商品查詢（SQL Server）
     */
    @GetMapping("/products/search")
    public ResponseEntity<List<Product>> findProductsByCategory(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        try {
            List<Product> products = testService.findProductsByCategory(category, minPrice, maxPrice);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            log.error("查詢商品失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試複雜 JOIN 查詢
     */
    @GetMapping("/orders/details")
    public ResponseEntity<List<Map<String, Object>>> findOrdersWithDetails(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            List<Map<String, Object>> orders = testService.findOrdersWithDetails(status, userId, startDate, endDate);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            log.error("查詢訂單詳情失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試統計查詢
     */
    @GetMapping("/orders/statistics")
    public ResponseEntity<Map<String, Object>> getOrderStatistics(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            Optional<Map<String, Object>> stats = testService.getOrderStatistics(status, startDate, endDate);
            return stats.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.noContent().build());
        } catch (Exception e) {
            log.error("查詢統計資料失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試計數查詢
     */
    @GetMapping("/users/count")
    public ResponseEntity<Map<String, Object>> countActiveUsers() {
        try {
            long count = testService.countActiveUsers();
            Map<String, Object> result = new HashMap<>();
            result.put("count", count);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("計數查詢失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試存在性查詢
     */
    @GetMapping("/users/exists/{username}")
    public ResponseEntity<Map<String, Object>> userExists(@PathVariable String username) {
        try {
            boolean exists = testService.userExists(username);
            Map<String, Object> result = new HashMap<>();
            result.put("username", username);
            result.put("exists", exists);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("存在性查詢失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試更新操作
     */
    @PutMapping("/users/{userId}/balance")
    public ResponseEntity<Map<String, Object>> updateUserBalance(
            @PathVariable Long userId,
            @RequestBody Map<String, BigDecimal> request) {
        try {
            BigDecimal newBalance = request.get("balance");
            int affected = testService.updateUserBalance(userId, newBalance);

            Map<String, Object> result = new HashMap<>();
            result.put("userId", userId);
            result.put("newBalance", newBalance);
            result.put("affectedRows", affected);

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("更新用戶餘額失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試插入操作
     */
    @PostMapping("/users")
    public ResponseEntity<Map<String, Object>> insertUser(@RequestBody Map<String, Object> request) {
        try {
            String username = (String) request.get("username");
            String email = (String) request.get("email");
            String fullName = (String) request.get("fullName");
            Integer age = (Integer) request.get("age");

            int affected = testService.insertUser(username, email, fullName, age);

            Map<String, Object> result = new HashMap<>();
            result.put("username", username);
            result.put("email", email);
            result.put("affectedRows", affected);
            result.put("success", affected > 0);

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("插入用戶失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試跨資料庫操作
     */
    @GetMapping("/cross-database")
    public ResponseEntity<Map<String, String>> demonstrateCrossDatabaseOperations() {
        try {
            testService.demonstrateCrossDatabaseOperations();

            Map<String, String> result = new HashMap<>();
            result.put("message", "跨資料庫操作執行完成，請查看日誌");

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("跨資料庫操作失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 Trim 功能
     */
    @GetMapping("/users/trim-test")
    public ResponseEntity<List<User>> findUsersWithTrim() {
        try {
            List<User> users = testService.findUsersWithTrim();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("Trim 功能測試失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // ================== PostgreSQL 專用端點 ==================

    /**
     * 測試 PostgreSQL 基本查詢 - 查詢活躍用戶
     */
    @GetMapping("/postgresql/users/active")
    public ResponseEntity<List<User>> findActiveUsersFromPostgreSQL() {
        try {
            List<User> users = testService.findActiveUsersFromPostgreSQL();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("PostgreSQL 查詢活躍用戶失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 PostgreSQL 原生 SQL 查詢
     */
    @GetMapping("/postgresql/users/native")
    public ResponseEntity<List<Map<String, Object>>> findUsersFromPostgreSQLWithNativeSQL(
            @RequestParam(required = false) Integer minAge) {
        try {
            List<Map<String, Object>> users = testService.findUsersFromPostgreSQLWithNativeSQL(minAge);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("PostgreSQL 原生 SQL 查詢失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 PostgreSQL 商品查詢
     */
    @GetMapping("/postgresql/products/search")
    public ResponseEntity<List<Product>> findProductsFromPostgreSQL(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        try {
            List<Product> products = testService.findProductsFromPostgreSQL(category, minPrice, maxPrice);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            log.error("PostgreSQL 查詢商品失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 PostgreSQL 單筆查詢
     */
    @GetMapping("/postgresql/users/{userId}")
    public ResponseEntity<User> findUserByIdFromPostgreSQL(@PathVariable Long userId) {
        try {
            Optional<User> user = testService.findUserByIdFromPostgreSQL(userId);
            return user.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("PostgreSQL 查詢用戶失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 PostgreSQL 計數查詢
     */
    @GetMapping("/postgresql/users/count")
    public ResponseEntity<Map<String, Object>> countActiveUsersFromPostgreSQL() {
        try {
            long count = testService.countActiveUsersFromPostgreSQL();
            Map<String, Object> result = new HashMap<>();
            result.put("count", count);
            result.put("database", "PostgreSQL");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("PostgreSQL 計數查詢失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 PostgreSQL 更新操作
     */
    @PutMapping("/postgresql/users/{userId}/balance")
    public ResponseEntity<Map<String, Object>> updateUserBalanceInPostgreSQL(
            @PathVariable Long userId,
            @RequestBody Map<String, BigDecimal> request) {
        try {
            BigDecimal newBalance = request.get("balance");
            int affected = testService.updateUserBalanceInPostgreSQL(userId, newBalance);

            Map<String, Object> result = new HashMap<>();
            result.put("userId", userId);
            result.put("newBalance", newBalance);
            result.put("affectedRows", affected);
            result.put("database", "PostgreSQL");

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("PostgreSQL 更新用戶餘額失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 PostgreSQL 插入操作
     */
    @PostMapping("/postgresql/users")
    public ResponseEntity<Map<String, Object>> insertUserIntoPostgreSQL(@RequestBody Map<String, Object> request) {
        try {
            String username = (String) request.get("username");
            String email = (String) request.get("email");
            String fullName = (String) request.get("fullName");
            Integer age = (Integer) request.get("age");

            int affected = testService.insertUserIntoPostgreSQL(username, email, fullName, age);

            Map<String, Object> result = new HashMap<>();
            result.put("username", username);
            result.put("email", email);
            result.put("affectedRows", affected);
            result.put("success", affected > 0);
            result.put("database", "PostgreSQL");

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("PostgreSQL 插入用戶失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試跨資料庫對比 - MySQL vs PostgreSQL
     */
    @GetMapping("/compare/mysql-postgresql")
    public ResponseEntity<Map<String, Object>> compareMySQLAndPostgreSQL() {
        try {
            Map<String, Object> comparison = testService.compareMySQLAndPostgreSQL();
            return ResponseEntity.ok(comparison);
        } catch (Exception e) {
            log.error("MySQL vs PostgreSQL 對比失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 PostgreSQL 特有功能
     */
    @GetMapping("/postgresql/features")
    public ResponseEntity<List<Map<String, Object>>> testPostgreSQLSpecificFeatures() {
        try {
            List<Map<String, Object>> features = testService.testPostgreSQLSpecificFeatures();
            return ResponseEntity.ok(features);
        } catch (Exception e) {
            log.error("PostgreSQL 特有功能測試失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // ================== SQL Server 專用端點 ==================

    /**
     * 測試 SQL Server 基本查詢 - 查詢活躍用戶
     */
    @GetMapping("/sqlserver/users/active")
    public ResponseEntity<List<User>> findActiveUsersFromSQLServer() {
        try {
            List<User> users = testService.findActiveUsersFromSQLServer();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("SQL Server 查詢活躍用戶失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 SQL Server 原生 SQL 查詢
     */
    @GetMapping("/sqlserver/users/native")
    public ResponseEntity<List<Map<String, Object>>> findUsersFromSQLServerWithNativeSQL(
            @RequestParam(required = false) Integer minAge) {
        try {
            List<Map<String, Object>> users = testService.findUsersFromSQLServerWithNativeSQL(minAge);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("SQL Server 原生 SQL 查詢失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 SQL Server 商品查詢
     */
    @GetMapping("/sqlserver/products/search")
    public ResponseEntity<List<Product>> findProductsFromSQLServer(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        try {
            List<Product> products = testService.findProductsFromSQLServer(category, minPrice, maxPrice);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            log.error("SQL Server 查詢商品失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 SQL Server 單筆查詢
     */
    @GetMapping("/sqlserver/users/{userId}")
    public ResponseEntity<User> findUserByIdFromSQLServer(@PathVariable Long userId) {
        try {
            Optional<User> user = testService.findUserByIdFromSQLServer(userId);
            return user.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("SQL Server 查詢用戶失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 SQL Server 計數查詢
     */
    @GetMapping("/sqlserver/users/count")
    public ResponseEntity<Map<String, Object>> countActiveUsersFromSQLServer() {
        try {
            long count = testService.countActiveUsersFromSQLServer();
            Map<String, Object> result = new HashMap<>();
            result.put("count", count);
            result.put("database", "SQL Server");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("SQL Server 計數查詢失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 SQL Server 更新操作
     */
    @PutMapping("/sqlserver/users/{userId}/balance")
    public ResponseEntity<Map<String, Object>> updateUserBalanceInSQLServer(
            @PathVariable Long userId,
            @RequestBody Map<String, BigDecimal> request) {
        try {
            BigDecimal newBalance = request.get("balance");
            int affected = testService.updateUserBalanceInSQLServer(userId, newBalance);

            Map<String, Object> result = new HashMap<>();
            result.put("userId", userId);
            result.put("newBalance", newBalance);
            result.put("affectedRows", affected);
            result.put("database", "SQL Server");

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("SQL Server 更新用戶餘額失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 SQL Server 插入操作
     */
    @PostMapping("/sqlserver/users")
    public ResponseEntity<Map<String, Object>> insertUserIntoSQLServer(@RequestBody Map<String, Object> request) {
        try {
            String username = (String) request.get("username");
            String email = (String) request.get("email");
            String fullName = (String) request.get("fullName");
            Integer age = (Integer) request.get("age");

            int affected = testService.insertUserIntoSQLServer(username, email, fullName, age);

            Map<String, Object> result = new HashMap<>();
            result.put("username", username);
            result.put("email", email);
            result.put("affectedRows", affected);
            result.put("success", affected > 0);
            result.put("database", "SQL Server");

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("SQL Server 插入用戶失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試 SQL Server 特有功能
     */
    @GetMapping("/sqlserver/features")
    public ResponseEntity<List<Map<String, Object>>> testSQLServerSpecificFeatures() {
        try {
            List<Map<String, Object>> features = testService.testSQLServerSpecificFeatures();
            return ResponseEntity.ok(features);
        } catch (Exception e) {
            log.error("SQL Server 特有功能測試失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 測試三資料庫全面對比 - MySQL vs PostgreSQL vs SQL Server
     */
    @GetMapping("/compare/all-databases")
    public ResponseEntity<Map<String, Object>> compareAllThreeDatabases() {
        try {
            Map<String, Object> comparison = testService.compareAllThreeDatabases();
            return ResponseEntity.ok(comparison);
        } catch (Exception e) {
            log.error("三資料庫對比失敗", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 健康檢查端點
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> result = new HashMap<>();
        result.put("status", "UP");
        result.put("framework", "FluentSQL");
        result.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.ok(result);
    }
}
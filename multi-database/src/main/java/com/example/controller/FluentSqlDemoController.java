package com.example.controller;

import com.example.dto.DebugResponse;
import com.example.dto.OrderDetailDTO;
import com.example.dto.ProductInventoryDTO;
import com.example.entity.User;
import com.example.service.FluentSqlDemoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * FluentSQL 動態查詢展示控制器
 *
 * 提供 REST API 來展示 FluentSQL 的動態 SQL 功能和 debug 能力
 */
@Slf4j
@RestController
@RequestMapping("/api/fluent/demo")
public class FluentSqlDemoController {

    @Autowired
    private FluentSqlDemoService demoService;

    /**
     * 首頁 - 顯示可用的 Demo API
     */
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> getDemoEndpoints() {
        Map<String, Object> response = new HashMap<>();
        response.put("title", "FluentSQL 動態查詢與 Debug 功能展示");
        response.put("timestamp", LocalDateTime.now());

        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("GET /api/fluent/demo/dynamic-users", "動態用戶查詢 (支援多個可選條件)");
        endpoints.put("GET /api/fluent/demo/dynamic-products", "動態商品庫存查詢");
        endpoints.put("GET /api/fluent/demo/dynamic-orders", "複雜訂單多表查詢 (3表 JOIN)");
        endpoints.put("GET /api/fluent/demo/debug/basic", "基礎 Debug 功能展示");
        endpoints.put("GET /api/fluent/demo/debug/complex", "複雜查詢 Debug 展示");
        endpoints.put("GET /api/fluent/demo/debug/validation", "參數驗證 Debug 展示");
        endpoints.put("GET /api/fluent/demo/statistics", "訂單統計查詢");

        response.put("available_endpoints", endpoints);

        Map<String, String> features = new HashMap<>();
        features.put("dynamic_sql", "支援 [condition] 語法的動態 SQL");
        features.put("debug_mode", "詳細的 SQL 處理流程追蹤");
        features.put("parameter_validation", "參數驗證和警告提示");
        features.put("multi_table_join", "多表聯查支援");
        features.put("performance_stats", "執行時間統計");

        response.put("features", features);

        return ResponseEntity.ok(response);
    }

    /**
     * 動態用戶查詢
     *
     * 展示基本的動態 SQL 功能，支援多個可選查詢條件
     */
    @GetMapping("/dynamic-users")
    public ResponseEntity<DebugResponse<List<User>>> dynamicUserSearch(
            @RequestParam(required = false, name = "username") String username,
            @RequestParam(required = false, name = "email") String email,
            @RequestParam(required = false, name = "fullName") String fullName,
            @RequestParam(required = false, name = "minAge") Integer minAge,
            @RequestParam(required = false, name = "maxAge") Integer maxAge,
            @RequestParam(required = false, name = "isActive") Boolean isActive,
            @RequestParam(required = false, name = "minBalance") BigDecimal minBalance,
            @RequestParam(required = false, name = "maxBalance") BigDecimal maxBalance,
            @RequestParam(required = false, name = "createdAfter") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdAfter,
            @RequestParam(required = false, name = "createdBefore") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdBefore,
            @RequestParam(defaultValue = "true", name = "debug") boolean debug) {

        log.info("執行動態用戶查詢 - debug: {}", debug);

        // 建立查詢參數
        Map<String, Object> params = new HashMap<>();
        if (username != null && !username.trim().isEmpty()) {
            params.put("username", "%" + username.trim() + "%");
        }
        if (email != null && !email.trim().isEmpty()) {
            params.put("email", "%" + email.trim() + "%");
        }
        if (fullName != null && !fullName.trim().isEmpty()) {
            params.put("fullName", "%" + fullName.trim() + "%");
        }
        if (minAge != null) params.put("minAge", minAge);
        if (maxAge != null) params.put("maxAge", maxAge);
        if (isActive != null) params.put("isActive", isActive);
        if (minBalance != null) params.put("minBalance", minBalance);
        if (maxBalance != null) params.put("maxBalance", maxBalance);
        if (createdAfter != null) params.put("createdAfter", createdAfter);
        if (createdBefore != null) params.put("createdBefore", createdBefore);

        log.info("查詢參數: {}", params);

        return ResponseEntity.ok(demoService.executeDynamicUserSearch(params, debug));
    }

    /**
     * 動態商品庫存查詢
     *
     * 展示商業邏輯的動態查詢，包含計算欄位
     */
    @GetMapping("/dynamic-products")
    public ResponseEntity<DebugResponse<List<ProductInventoryDTO>>> dynamicProductSearch(
            @RequestParam(required = false, name = "category") String category,
            @RequestParam(required = false, name = "manufacturer") String manufacturer,
            @RequestParam(required = false, name = "isAvailable") Boolean isAvailable,
            @RequestParam(required = false, name = "productName") String productName,
            @RequestParam(required = false, name = "productCode") String productCode,
            @RequestParam(required = false, name = "minStock") Integer minStock,
            @RequestParam(required = false, name = "maxStock") Integer maxStock,
            @RequestParam(required = false, name = "minPrice") BigDecimal minPrice,
            @RequestParam(required = false, name = "maxPrice") BigDecimal maxPrice,
            @RequestParam(defaultValue = "true", name = "debug") boolean debug) {

        log.info("執行動態商品查詢 - debug: {}", debug);

        Map<String, Object> params = new HashMap<>();
        if (category != null && !category.trim().isEmpty()) {
            params.put("category", category.trim());
        }
        if (manufacturer != null && !manufacturer.trim().isEmpty()) {
            params.put("manufacturer", manufacturer.trim());
        }
        if (isAvailable != null) params.put("isAvailable", isAvailable);
        if (productName != null && !productName.trim().isEmpty()) {
            params.put("productNameLike", "%" + productName.trim() + "%");
        }
        if (productCode != null && !productCode.trim().isEmpty()) {
            params.put("productCode", productCode.trim());
        }
        if (minStock != null) params.put("minStock", minStock);
        if (maxStock != null) params.put("maxStock", maxStock);
        if (minPrice != null) params.put("minPrice", minPrice);
        if (maxPrice != null) params.put("maxPrice", maxPrice);

        log.info("商品查詢參數: {}", params);

        return ResponseEntity.ok(demoService.executeDynamicProductSearch(params, debug));
    }

    /**
     * 複雜訂單多表查詢
     *
     * 展示最複雜的動態 SQL，包含 3 表 JOIN 和多個動態條件
     */
    @GetMapping("/dynamic-orders")
    public ResponseEntity<DebugResponse<List<OrderDetailDTO>>> dynamicOrderSearch(
            @RequestParam(required = false, name = "orderStatus") String orderStatus,
            @RequestParam(required = false, name = "startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false, name = "endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, name = "minAmount") BigDecimal minAmount,
            @RequestParam(required = false, name = "maxAmount") BigDecimal maxAmount,
            @RequestParam(required = false, name = "paymentMethod") String paymentMethod,
            @RequestParam(required = false, name = "username") String username,
            @RequestParam(required = false, name = "userEmail") String userEmail,
            @RequestParam(required = false, name = "userActive") Boolean userActive,
            @RequestParam(required = false, name = "productCategory") String productCategory,
            @RequestParam(required = false, name = "productName") String productName,
            @RequestParam(required = false, name = "manufacturer") String manufacturer,
            @RequestParam(required = false, name = "minPrice") BigDecimal minPrice,
            @RequestParam(required = false, name = "maxPrice") BigDecimal maxPrice,
            @RequestParam(defaultValue = "true", name = "debug") boolean debug) {

        log.info("執行複雜訂單查詢 - debug: {}", debug);

        Map<String, Object> params = new HashMap<>();
        if (orderStatus != null && !orderStatus.trim().isEmpty()) {
            params.put("orderStatus", orderStatus.trim());
        }
        if (startDate != null) params.put("startDate", startDate);
        if (endDate != null) params.put("endDate", endDate);
        if (minAmount != null) params.put("minAmount", minAmount);
        if (maxAmount != null) params.put("maxAmount", maxAmount);
        if (paymentMethod != null && !paymentMethod.trim().isEmpty()) {
            params.put("paymentMethod", paymentMethod.trim());
        }
        if (username != null && !username.trim().isEmpty()) {
            params.put("username", username.trim());
        }
        if (userEmail != null && !userEmail.trim().isEmpty()) {
            params.put("userEmail", userEmail.trim());
        }
        if (userActive != null) params.put("userActive", userActive);
        if (productCategory != null && !productCategory.trim().isEmpty()) {
            params.put("productCategory", productCategory.trim());
        }
        if (productName != null && !productName.trim().isEmpty()) {
            params.put("productName", "%" + productName.trim() + "%");
        }
        if (manufacturer != null && !manufacturer.trim().isEmpty()) {
            params.put("manufacturer", manufacturer.trim());
        }
        if (minPrice != null) params.put("minPrice", minPrice);
        if (maxPrice != null) params.put("maxPrice", maxPrice);

        log.info("複雜查詢參數: {}", params);

        return ResponseEntity.ok(demoService.executeComplexOrderQuery(params, debug));
    }

    /**
     * 基礎 Debug 功能展示
     *
     * 使用固定參數展示 debug 輸出
     */
    @GetMapping("/debug/basic")
    public ResponseEntity<DebugResponse<List<User>>> basicDebugDemo() {
        log.info("執行基礎 Debug 展示");

        Map<String, Object> params = new HashMap<>();
        params.put("isActive", true);
        params.put("minAge", 18);

        return ResponseEntity.ok(demoService.executeDynamicUserSearch(params, true));
    }

    /**
     * 複雜 Debug 功能展示
     *
     * 使用複雜查詢展示詳細的 debug 資訊
     */
    @GetMapping("/debug/complex")
    public ResponseEntity<DebugResponse<List<OrderDetailDTO>>> complexDebugDemo() {
        log.info("執行複雜 Debug 展示");

        Map<String, Object> params = new HashMap<>();
        params.put("orderStatus", "COMPLETED");
        params.put("startDate", LocalDate.now().minusDays(30));
        params.put("productCategory", "Electronics");
        params.put("userActive", true);

        return ResponseEntity.ok(demoService.executeComplexOrderQuery(params, true));
    }

    /**
     * 參數驗證 Debug 展示
     *
     * 故意提供錯誤/多餘的參數來展示驗證功能
     */
    @GetMapping("/debug/validation")
    public ResponseEntity<DebugResponse<List<User>>> validationDebugDemo() {
        log.info("執行參數驗證 Debug 展示");

        Map<String, Object> params = new HashMap<>();
        params.put("isActive", true);
        params.put("unusedParam", "這個參數不會被使用");  // 故意的未使用參數
        params.put("password", "secretPassword123");     // 敏感參數

        return ResponseEntity.ok(demoService.executeDynamicUserSearch(params, true));
    }

    /**
     * 統計查詢展示
     *
     * 使用現有的統計 SQL 展示聚合查詢
     */
    @GetMapping("/statistics")
    public ResponseEntity<DebugResponse<List<Map<String, Object>>>> orderStatistics(
            @RequestParam(required = false, name = "status") String status,
            @RequestParam(required = false, name = "startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false, name = "endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, name = "userId") Long userId,
            @RequestParam(defaultValue = "true", name = "debug") boolean debug) {

        log.info("執行統計查詢 - debug: {}", debug);

        Map<String, Object> params = new HashMap<>();
        if (status != null && !status.trim().isEmpty()) {
            params.put("status", status.trim());
        }
        if (startDate != null) params.put("startDate", startDate);
        if (endDate != null) params.put("endDate", endDate);
        if (userId != null) params.put("userId", userId);

        log.info("統計查詢參數: {}", params);

        return ResponseEntity.ok(demoService.executeOrderStatistics(params, debug));
    }

    /**
     * 簡單查詢測試 - 確保能看到 MAP → VO 轉換
     */
    @GetMapping("/debug/simple")
    public ResponseEntity<DebugResponse<List<User>>> simpleQueryTest() {
        log.info("執行簡單查詢測試");

        Map<String, Object> params = new HashMap<>();

        return ResponseEntity.ok(executeSimpleUserQuery(params, true));
    }

    @Autowired
    private io.github.audichuang.fluentsql.FluentSql fluentSql;

    private DebugResponse<List<User>> executeSimpleUserQuery(Map<String, Object> params, boolean debug) {
        log.info("執行簡單用戶查詢，參數: {}, debug: {}", params, debug);

        long startTime = System.currentTimeMillis();

        try {
            List<User> users;
            if (debug) {
                io.github.audichuang.fluentsql.FluentSql.Query query = fluentSql.from("postgresql-ai")
                        .sqlFile("postgresql/simpleUserQuery")
                        .debug();
                users = query.as(User.class).getList();
            } else {
                io.github.audichuang.fluentsql.FluentSql.Query query = fluentSql.from("postgresql-ai")
                        .sqlFile("postgresql/simpleUserQuery");
                users = query.as(User.class).getList();
            }

            long executionTime = System.currentTimeMillis() - startTime;
            log.info("簡單用戶查詢完成，查到 {} 筆資料，耗時 {} ms", users.size(), executionTime);

            DebugResponse<List<User>> response = DebugResponse.success(users,
                String.format("查詢成功，共找到 %d 筆用戶資料", users.size()));
            response.setExecutionTime(executionTime);

            return response;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("簡單用戶查詢失敗: {}", e.getMessage(), e);

            DebugResponse<List<User>> errorResponse = DebugResponse.error("查詢失敗: " + e.getMessage());
            errorResponse.setExecutionTime(executionTime);
            return errorResponse;
        }
    }
}
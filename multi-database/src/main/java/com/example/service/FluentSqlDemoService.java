package com.example.service;

import com.example.dto.DebugResponse;
import com.example.dto.OrderDetailDTO;
import com.example.dto.ProductInventoryDTO;
import com.example.entity.User;
import io.github.audichuang.fluentsql.FluentSql;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import io.github.audichuang.fluentsql.FluentSql.Query;

/**
 * FluentSQL 動態查詢展示服務
 *
 * 提供多種複雜查詢的業務邏輯實現，展示 FluentSQL 的動態 SQL 和 Debug 功能
 */
@Slf4j
@Service
public class FluentSqlDemoService {

    @Autowired
    private FluentSql fluentSql;

    /**
     * 執行動態用戶查詢
     *
     * @param params 查詢參數
     * @param debug  是否啟用 debug 模式
     * @return 查詢結果和 debug 資訊
     */
    public DebugResponse<List<User>> executeDynamicUserSearch(Map<String, Object> params, boolean debug) {
        log.info("執行動態用戶查詢，參數: {}, debug: {}", params, debug);

        long startTime = System.currentTimeMillis();

        try {
            // 使用 FluentSQL 執行動態查詢
            List<User> users;
            if (debug) {
                Query query = fluentSql.from("postgresql-ai")
                        .sqlFile("postgresql/userDynamicSearch")
                        .debug();
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    query.param(entry.getKey(), entry.getValue());
                }
                users = query.as(User.class).getList();
            } else {
                Query query = fluentSql.from("postgresql-ai")
                        .sqlFile("postgresql/userDynamicSearch");
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    query.param(entry.getKey(), entry.getValue());
                }
                users = query.as(User.class).getList();
            }

            long executionTime = System.currentTimeMillis() - startTime;
            log.info("動態用戶查詢完成，查到 {} 筆資料，耗時 {} ms", users.size(), executionTime);

            // 建立成功回應
            DebugResponse<List<User>> response = DebugResponse.success(users,
                String.format("查詢成功，共找到 %d 筆用戶資料", users.size()));
            response.setExecutionTime(executionTime);

            // 如果啟用 debug，設置 debug 資訊
            if (debug) {
                DebugResponse.DebugInfo debugInfo = new DebugResponse.DebugInfo();
                debugInfo.setSqlFileName("userDynamicSearch.sql");
                debugInfo.setDataSource("postgresql-ai");
                debugInfo.setOperation("SELECT");
                debugInfo.setTargetType("User");
                debugInfo.setResultCount(users.size());
                debugInfo.setInputParams(params);
                debugInfo.setQueryExecutionTime(executionTime);
                response.setDebugInfo(debugInfo);
            }

            return response;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("動態用戶查詢失敗: {}", e.getMessage(), e);

            DebugResponse<List<User>> errorResponse = DebugResponse.error("查詢失敗: " + e.getMessage());
            errorResponse.setExecutionTime(executionTime);

            if (debug) {
                DebugResponse.DebugInfo debugInfo = new DebugResponse.DebugInfo();
                debugInfo.setSqlFileName("userDynamicSearch.sql");
                debugInfo.setDataSource("postgresql-ai");
                debugInfo.setOperation("SELECT");
                debugInfo.setHasError(true);
                debugInfo.setErrorType(e.getClass().getSimpleName());
                debugInfo.setErrorMessage(e.getMessage());
                debugInfo.setInputParams(params);
                errorResponse.setDebugInfo(debugInfo);
            }

            return errorResponse;
        }
    }

    /**
     * 執行動態商品查詢
     *
     * @param params 查詢參數
     * @param debug  是否啟用 debug 模式
     * @return 查詢結果和 debug 資訊
     */
    public DebugResponse<List<ProductInventoryDTO>> executeDynamicProductSearch(Map<String, Object> params, boolean debug) {
        log.info("執行動態商品查詢，參數: {}, debug: {}", params, debug);

        long startTime = System.currentTimeMillis();

        try {
            // 使用 FluentSQL 執行動態查詢
            List<ProductInventoryDTO> products;
            if (debug) {
                Query query = fluentSql.from("postgresql-ai")
                        .sqlFile("postgresql/productInventory")
                        .debug();
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    query.param(entry.getKey(), entry.getValue());
                }
                products = query.as(ProductInventoryDTO.class).getList();
            } else {
                Query query = fluentSql.from("postgresql-ai")
                        .sqlFile("postgresql/productInventory");
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    query.param(entry.getKey(), entry.getValue());
                }
                products = query.as(ProductInventoryDTO.class).getList();
            }

            long executionTime = System.currentTimeMillis() - startTime;
            log.info("動態商品查詢完成，查到 {} 筆資料，耗時 {} ms", products.size(), executionTime);

            // 建立成功回應
            DebugResponse<List<ProductInventoryDTO>> response = DebugResponse.success(products,
                String.format("查詢成功，共找到 %d 筆商品資料", products.size()));
            response.setExecutionTime(executionTime);

            // 如果啟用 debug，設置 debug 資訊
            if (debug) {
                DebugResponse.DebugInfo debugInfo = new DebugResponse.DebugInfo();
                debugInfo.setSqlFileName("productInventory.sql");
                debugInfo.setDataSource("postgresql-ai");
                debugInfo.setOperation("SELECT");
                debugInfo.setTargetType("ProductInventoryDTO");
                debugInfo.setResultCount(products.size());
                debugInfo.setInputParams(params);
                debugInfo.setQueryExecutionTime(executionTime);
                response.setDebugInfo(debugInfo);
            }

            return response;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("動態商品查詢失敗: {}", e.getMessage(), e);

            DebugResponse<List<ProductInventoryDTO>> errorResponse = DebugResponse.error("查詢失敗: " + e.getMessage());
            errorResponse.setExecutionTime(executionTime);

            if (debug) {
                DebugResponse.DebugInfo debugInfo = new DebugResponse.DebugInfo();
                debugInfo.setSqlFileName("productInventory.sql");
                debugInfo.setDataSource("postgresql-ai");
                debugInfo.setOperation("SELECT");
                debugInfo.setHasError(true);
                debugInfo.setErrorType(e.getClass().getSimpleName());
                debugInfo.setErrorMessage(e.getMessage());
                debugInfo.setInputParams(params);
                errorResponse.setDebugInfo(debugInfo);
            }

            return errorResponse;
        }
    }

    /**
     * 執行複雜訂單查詢（3表聯查）
     *
     * @param params 查詢參數
     * @param debug  是否啟用 debug 模式
     * @return 查詢結果和 debug 資訊
     */
    public DebugResponse<List<OrderDetailDTO>> executeComplexOrderQuery(Map<String, Object> params, boolean debug) {
        log.info("執行複雜訂單查詢，參數: {}, debug: {}", params, debug);

        long startTime = System.currentTimeMillis();

        try {
            // 使用 FluentSQL 執行複雜的 3 表聯查
            List<OrderDetailDTO> orders;
            if (debug) {
                Query query = fluentSql.from("postgresql-ai")
                        .sqlFile("postgresql/orderComplexQuery")
                        .debug();
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    query.param(entry.getKey(), entry.getValue());
                }
                orders = query.as(OrderDetailDTO.class).getList();
            } else {
                Query query = fluentSql.from("postgresql-ai")
                        .sqlFile("postgresql/orderComplexQuery");
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    query.param(entry.getKey(), entry.getValue());
                }
                orders = query.as(OrderDetailDTO.class).getList();
            }

            long executionTime = System.currentTimeMillis() - startTime;
            log.info("複雜訂單查詢完成，查到 {} 筆資料，耗時 {} ms", orders.size(), executionTime);

            // 建立成功回應
            DebugResponse<List<OrderDetailDTO>> response = DebugResponse.success(orders,
                String.format("查詢成功，共找到 %d 筆訂單資料", orders.size()));
            response.setExecutionTime(executionTime);

            // 如果啟用 debug，設置 debug 資訊
            if (debug) {
                DebugResponse.DebugInfo debugInfo = new DebugResponse.DebugInfo();
                debugInfo.setSqlFileName("orderComplexQuery.sql");
                debugInfo.setDataSource("postgresql-ai");
                debugInfo.setOperation("SELECT");
                debugInfo.setTargetType("OrderDetailDTO");
                debugInfo.setResultCount(orders.size());
                debugInfo.setInputParams(params);
                debugInfo.setQueryExecutionTime(executionTime);
                response.setDebugInfo(debugInfo);
            }

            return response;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("複雜訂單查詢失敗: {}", e.getMessage(), e);

            DebugResponse<List<OrderDetailDTO>> errorResponse = DebugResponse.error("查詢失敗: " + e.getMessage());
            errorResponse.setExecutionTime(executionTime);

            if (debug) {
                DebugResponse.DebugInfo debugInfo = new DebugResponse.DebugInfo();
                debugInfo.setSqlFileName("orderComplexQuery.sql");
                debugInfo.setDataSource("postgresql-ai");
                debugInfo.setOperation("SELECT");
                debugInfo.setHasError(true);
                debugInfo.setErrorType(e.getClass().getSimpleName());
                debugInfo.setErrorMessage(e.getMessage());
                debugInfo.setInputParams(params);
                errorResponse.setDebugInfo(debugInfo);
            }

            return errorResponse;
        }
    }

    /**
     * 執行訂單統計查詢
     *
     * @param params 查詢參數
     * @param debug  是否啟用 debug 模式
     * @return 查詢結果和 debug 資訊
     */
    public DebugResponse<List<Map<String, Object>>> executeOrderStatistics(Map<String, Object> params, boolean debug) {
        log.info("執行統計查詢，參數: {}, debug: {}", params, debug);

        long startTime = System.currentTimeMillis();

        try {
            // 使用現有的統計 SQL
            List<Map<String, Object>> statistics;
            if (debug) {
                Query query = fluentSql.from("postgresql-ai")
                        .sqlFile("postgresql/getOrderStatistics")
                        .debug();
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    query.param(entry.getKey(), entry.getValue());
                }
                statistics = query.getList();
            } else {
                Query query = fluentSql.from("postgresql-ai")
                        .sqlFile("postgresql/getOrderStatistics");
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    query.param(entry.getKey(), entry.getValue());
                }
                statistics = query.getList();
            }

            long executionTime = System.currentTimeMillis() - startTime;
            log.info("統計查詢完成，查到 {} 筆資料，耗時 {} ms", statistics.size(), executionTime);

            // 建立成功回應
            DebugResponse<List<Map<String, Object>>> response = DebugResponse.success(statistics,
                String.format("查詢成功，共找到 %d 筆統計資料", statistics.size()));
            response.setExecutionTime(executionTime);

            // 如果啟用 debug，設置 debug 資訊
            if (debug) {
                DebugResponse.DebugInfo debugInfo = new DebugResponse.DebugInfo();
                debugInfo.setSqlFileName("getOrderStatistics.sql");
                debugInfo.setDataSource("postgresql-ai");
                debugInfo.setOperation("SELECT");
                debugInfo.setTargetType("Map<String, Object>");
                debugInfo.setResultCount(statistics.size());
                debugInfo.setInputParams(params);
                debugInfo.setQueryExecutionTime(executionTime);
                response.setDebugInfo(debugInfo);
            }

            return response;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("統計查詢失敗: {}", e.getMessage(), e);

            DebugResponse<List<Map<String, Object>>> errorResponse = DebugResponse.error("查詢失敗: " + e.getMessage());
            errorResponse.setExecutionTime(executionTime);

            if (debug) {
                DebugResponse.DebugInfo debugInfo = new DebugResponse.DebugInfo();
                debugInfo.setSqlFileName("getOrderStatistics.sql");
                debugInfo.setDataSource("postgresql-ai");
                debugInfo.setOperation("SELECT");
                debugInfo.setHasError(true);
                debugInfo.setErrorType(e.getClass().getSimpleName());
                debugInfo.setErrorMessage(e.getMessage());
                debugInfo.setInputParams(params);
                errorResponse.setDebugInfo(debugInfo);
            }

            return errorResponse;
        }
    }
}
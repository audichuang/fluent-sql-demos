package com.example.service;

import com.example.dto.request.ModeTestRequest;
import com.example.dto.response.ModeTestResponse;
import com.example.entity.TestUser;
import io.github.audichuang.fluentsql.FluentSql;
import io.github.audichuang.fluentsql.debug.DebugContext;
import io.github.audichuang.fluentsql.debug.SqlDebugInfo;
import io.github.audichuang.fluentsql.util.ParamMasker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * FluentSQL 模式測試服務
 * 提供預設、增強、舊版三種模式的完整測試功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FluentSqlModeService {

    private final FluentSql fluentSql;

    /**
     * 測試 CREATE 操作在不同模式下的行為
     */
    @Transactional
    public ModeTestResponse<TestUser> testCreateOperation(ModeTestRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("測試 CREATE 操作 - 模式: {}", request.getMode());

            // 準備測試資料
            Map<String, Object> createParams = buildCreateParams(request);

            // 根據模式執行查詢
            var query = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userCreate")
                    .paramMap(createParams)
                    .debug();

            // 套用模式
            query = applyMode(query, request.getMode());

            // 執行新增操作
            int result = query.execute();

            // 取得 Debug 資訊
            SqlDebugInfo debugInfo = DebugContext.getLastBuiltDebugInfo();
            long executionTime = System.currentTimeMillis() - startTime;

            if (result > 0) {
                // 查詢剛新增的用戶
                TestUser createdUser = getLastCreatedUser(request);

                return buildSuccessResponse(request.getMode(), createdUser,
                    "CREATE 操作成功", debugInfo, executionTime);
            } else {
                return ModeTestResponse.error(request.getMode(),
                    "CREATE 操作失敗 - 未新增任何記錄", "CREATE_FAILED");
            }

        } catch (Exception e) {
            log.error("CREATE 操作測試失敗", e);
            long executionTime = System.currentTimeMillis() - startTime;
            return buildErrorResponse(request.getMode(), e, executionTime);
        }
    }

    /**
     * 測試 READ 操作在不同模式下的行為
     */
    @Transactional(readOnly = true)
    public ModeTestResponse<List<TestUser>> testReadOperation(ModeTestRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("測試 READ 操作 - 模式: {}, 參數: {}", request.getMode(), request);

            // 檢查 ThreadLocal 清理前狀態
            String threadLocalBefore = checkThreadLocalState();

            // 準備查詢參數
            Map<String, Object> queryParams = buildReadParams(request);

            // 根據模式執行查詢
            var query = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("test/dynamic_conditions")
                    .paramMap(queryParams)
                    .debug();

            // 套用模式
            query = applyMode(query, request.getMode());

            // 執行查詢
            List<TestUser> results = query.as(TestUser.class).getList();

            // 取得 Debug 資訊
            SqlDebugInfo debugInfo = DebugContext.getLastBuiltDebugInfo();

            // 檢查 ThreadLocal 清理後狀態
            String threadLocalAfter = checkThreadLocalState();

            long executionTime = System.currentTimeMillis() - startTime;

            var response = buildSuccessResponse(request.getMode(), results,
                "READ 操作成功", debugInfo, executionTime);

            // 加入 ThreadLocal 測試結果
            response.setThreadLocalBefore(threadLocalBefore);
            response.setThreadLocalAfter(threadLocalAfter);
            response.setThreadLocalCleaned(isThreadLocalCleaned(threadLocalAfter));

            return response;

        } catch (Exception e) {
            log.error("READ 操作測試失敗", e);
            long executionTime = System.currentTimeMillis() - startTime;
            return buildErrorResponse(request.getMode(), e, executionTime);
        }
    }

    /**
     * 測試 UPDATE 操作在不同模式下的行為
     */
    @Transactional
    public ModeTestResponse<Integer> testUpdateOperation(ModeTestRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("測試 UPDATE 操作 - 模式: {}", request.getMode());

            // 準備更新參數
            Map<String, Object> updateParams = buildUpdateParams(request);

            // 根據模式執行更新
            var query = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("test/dynamic_update")
                    .paramMap(updateParams)
                    .debug();

            // 套用模式
            query = applyMode(query, request.getMode());

            // 執行更新操作
            int updateCount = query.execute();

            // 取得 Debug 資訊
            SqlDebugInfo debugInfo = DebugContext.getLastBuiltDebugInfo();
            long executionTime = System.currentTimeMillis() - startTime;

            return buildSuccessResponse(request.getMode(), updateCount,
                String.format("UPDATE 操作成功，影響 %d 筆記錄", updateCount),
                debugInfo, executionTime);

        } catch (Exception e) {
            log.error("UPDATE 操作測試失敗", e);
            long executionTime = System.currentTimeMillis() - startTime;
            return buildErrorResponse(request.getMode(), e, executionTime);
        }
    }

    /**
     * 測試 DELETE 操作在不同模式下的行為
     */
    @Transactional
    public ModeTestResponse<Integer> testDeleteOperation(ModeTestRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("測試 DELETE 操作 - 模式: {}", request.getMode());

            // 準備刪除參數
            Map<String, Object> deleteParams = buildDeleteParams(request);

            // 根據模式執行刪除
            var query = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userDelete")
                    .paramMap(deleteParams)
                    .debug();

            // 套用模式
            query = applyMode(query, request.getMode());

            // 執行刪除操作
            int deleteCount = query.execute();

            // 取得 Debug 資訊
            SqlDebugInfo debugInfo = DebugContext.getLastBuiltDebugInfo();
            long executionTime = System.currentTimeMillis() - startTime;

            return buildSuccessResponse(request.getMode(), deleteCount,
                String.format("DELETE 操作成功，刪除 %d 筆記錄", deleteCount),
                debugInfo, executionTime);

        } catch (Exception e) {
            log.error("DELETE 操作測試失敗", e);
            long executionTime = System.currentTimeMillis() - startTime;
            return buildErrorResponse(request.getMode(), e, executionTime);
        }
    }

    /**
     * 測試 COUNT 操作在不同模式下的行為
     */
    @Transactional(readOnly = true)
    public ModeTestResponse<Long> testCountOperation(ModeTestRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("測試 COUNT 操作 - 模式: {}", request.getMode());

            // 準備查詢參數
            Map<String, Object> queryParams = buildReadParams(request);

            // 根據模式執行 COUNT 查詢
            var query = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("test/dynamic_conditions")
                    .paramMap(queryParams)
                    .debug();

            // 套用模式
            query = applyMode(query, request.getMode());

            // 執行 COUNT 查詢
            long count = query.count();

            // 取得 Debug 資訊
            SqlDebugInfo debugInfo = DebugContext.getLastBuiltDebugInfo();
            long executionTime = System.currentTimeMillis() - startTime;

            return buildSuccessResponse(request.getMode(), count,
                String.format("COUNT 操作成功，找到 %d 筆記錄", count),
                debugInfo, executionTime);

        } catch (Exception e) {
            log.error("COUNT 操作測試失敗", e);
            long executionTime = System.currentTimeMillis() - startTime;
            return buildErrorResponse(request.getMode(), e, executionTime);
        }
    }

    /**
     * 測試敏感參數遮罩功能
     */
    public ModeTestResponse<Map<String, Object>> testParameterMasking(Map<String, Object> params) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("測試參數遮罩功能");

            // 原始參數
            Map<String, Object> originalParams = new HashMap<>(params);

            // 遮罩後參數
            Map<String, Object> maskedParams = ParamMasker.masked(params);

            // 建立測試結果
            Map<String, Object> result = new HashMap<>();
            result.put("originalCount", originalParams.size());
            result.put("maskedCount", maskedParams.size());
            result.put("hasSensitiveParams", !originalParams.equals(maskedParams));

            // 找出被遮罩的參數
            List<String> maskedKeys = originalParams.entrySet().stream()
                    .filter(entry -> {
                        Object maskedValue = maskedParams.get(entry.getKey());
                        return "***MASKED***".equals(maskedValue);
                    })
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            result.put("maskedParameters", maskedKeys);

            long executionTime = System.currentTimeMillis() - startTime;

            var response = ModeTestResponse.success("MASKING_TEST", result, "參數遮罩測試成功");
            response.setExecutionTime(executionTime);
            response.setInputParameters(originalParams);
            response.setMaskedParameters(maskedParams);

            return response;

        } catch (Exception e) {
            log.error("參數遮罩測試失敗", e);
            long executionTime = System.currentTimeMillis() - startTime;
            return buildErrorResponse("MASKING_TEST", e, executionTime);
        }
    }

    /**
     * 比較不同模式的處理結果
     */
    @Transactional(readOnly = true)
    public ModeTestResponse<Map<String, Object>> compareModes(ModeTestRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("比較不同模式的處理結果");

            Map<String, Object> comparisonResult = new HashMap<>();

            // 測試預設模式
            request.setMode("DEFAULT");
            var defaultResult = testReadOperation(request);

            // 測試增強模式
            request.setMode("ENHANCED");
            var enhancedResult = testReadOperation(request);

            // 測試舊版模式
            request.setMode("LEGACY");
            var legacyResult = testReadOperation(request);

            comparisonResult.put("defaultMode", summarizeResult(defaultResult));
            comparisonResult.put("enhancedMode", summarizeResult(enhancedResult));
            comparisonResult.put("legacyMode", summarizeResult(legacyResult));

            long executionTime = System.currentTimeMillis() - startTime;

            var response = ModeTestResponse.success("COMPARISON", comparisonResult, "模式比較完成");
            response.setExecutionTime(executionTime);

            return response;

        } catch (Exception e) {
            log.error("模式比較測試失敗", e);
            long executionTime = System.currentTimeMillis() - startTime;
            return buildErrorResponse("COMPARISON", e, executionTime);
        }
    }

    // === 輔助方法 ===

    private FluentSql.Query applyMode(FluentSql.Query query, String mode) {
        switch (mode.toUpperCase()) {
            case "ENHANCED":
                return query.enhancedMode();
            case "LEGACY":
                return query.legacyMode();
            case "DEFAULT":
            default:
                return query; // 預設模式不需要特別設定
        }
    }

    private Map<String, Object> buildCreateParams(ModeTestRequest request) {
        Map<String, Object> params = new HashMap<>();
        params.put("username", request.getUsername() != null ? request.getUsername() : "test_user_" + System.currentTimeMillis());
        params.put("email", request.getEmail() != null ? request.getEmail() : "test@example.com");
        params.put("age", request.getMinAge() != null ? request.getMinAge() : 25);
        params.put("isActive", request.getIsActive() != null ? request.getIsActive() : true);
        return params;
    }

    private Map<String, Object> buildReadParams(ModeTestRequest request) {
        Map<String, Object> params = new HashMap<>();

        // 字串參數
        if (request.getUsername() != null) params.put("name", request.getUsername());
        if (request.getEmail() != null) params.put("email", request.getEmail());
        if (request.getNameLike() != null) params.put("nameLike", request.getNameLike());

        // 數值參數
        if (request.getMinAge() != null) params.put("minAge", request.getMinAge());
        if (request.getMaxAge() != null) params.put("maxAge", request.getMaxAge());
        if (request.getUserId() != null) params.put("userId", request.getUserId());

        // 布林參數
        if (request.getIsActive() != null) params.put("active", request.getIsActive());

        // 日期參數
        if (request.getStartDate() != null) params.put("startDate", request.getStartDate());
        if (request.getEndDate() != null) params.put("endDate", request.getEndDate());

        // 陣列參數
        if (request.getUserIds() != null) params.put("userIds", request.getUserIds());
        if (request.getStatusList() != null) params.put("statusList", request.getStatusList());

        // 特殊條件
        if (request.getCheckEmailNull() != null) params.put("checkEmailNull", request.getCheckEmailNull());
        if (request.getCheckEmailNotNull() != null) params.put("checkEmailNotNull", request.getCheckEmailNotNull());

        // 分頁參數
        if (request.getOrderBy() != null) params.put("orderBy", request.getOrderBy());
        params.put("limit", request.getSize());
        params.put("offset", request.getPage() * request.getSize());

        return params;
    }

    private Map<String, Object> buildUpdateParams(ModeTestRequest request) {
        Map<String, Object> params = new HashMap<>();

        // SET 參數
        if (request.getUsername() != null) params.put("SET_USER_NAME", request.getUsername());
        if (request.getEmail() != null) params.put("SET_EMAIL", request.getEmail());
        if (request.getMinAge() != null) params.put("SET_AGE", request.getMinAge());
        if (request.getIsActive() != null) params.put("SET_ACTIVE", request.getIsActive());

        // WHERE 參數
        if (request.getUserId() != null) params.put("WHERE_USER_ID", request.getUserId());
        if (request.getStartDate() != null) params.put("WHERE_START_DATE", request.getStartDate());
        if (request.getEndDate() != null) params.put("WHERE_END_DATE", request.getEndDate());

        return params;
    }

    private Map<String, Object> buildDeleteParams(ModeTestRequest request) {
        Map<String, Object> params = new HashMap<>();

        if (request.getUserId() != null) params.put("userId", request.getUserId());
        if (request.getUserIds() != null && !request.getUserIds().isEmpty()) {
            params.put("userIds", request.getUserIds());
        }

        return params;
    }

    private TestUser getLastCreatedUser(ModeTestRequest request) {
        List<TestUser> users = fluentSql
                .from("postgresql-ai")
                .nativeSql("SELECT * FROM test_users ORDER BY user_id DESC LIMIT 1")
                .as(TestUser.class)
                .getList();

        return users.isEmpty() ? null : users.get(0);
    }

    private <T> ModeTestResponse<T> buildSuccessResponse(String mode, T data, String message,
                                                       SqlDebugInfo debugInfo, long executionTime) {
        var response = ModeTestResponse.success(mode, data, message);
        response.setExecutionTime(executionTime);

        if (debugInfo != null) {
            response.setOriginalSql(debugInfo.getOriginalSql());
            response.setProcessedSql(debugInfo.getProcessedSql());
            response.setFinalSql(debugInfo.getFinalSql());
            response.setInputParameters(debugInfo.getInputParams());
            response.setMaskedParameters(ParamMasker.masked(debugInfo.getInputParams()));

            if (data instanceof List) {
                response.setCount((long) ((List<?>) data).size());
            } else if (data instanceof Long) {
                response.setCount((Long) data);
            } else if (data instanceof Integer) {
                response.setCount(((Integer) data).longValue());
            }
        }

        return response;
    }

    private <T> ModeTestResponse<T> buildErrorResponse(String mode, Exception e, long executionTime) {
        var response = ModeTestResponse.<T>error(mode, "操作失敗: " + e.getMessage(), "OPERATION_ERROR");
        response.setExecutionTime(executionTime);
        response.setErrorDetails(e.getClass().getSimpleName() + ": " + e.getMessage());
        return response;
    }

    private String checkThreadLocalState() {
        try {
            SqlDebugInfo debugInfo = DebugContext.getLastBuiltDebugInfo();
            return debugInfo != null ? "有 Debug 資訊" : "無 Debug 資訊";
        } catch (Exception e) {
            return "檢查失敗: " + e.getMessage();
        }
    }

    private boolean isThreadLocalCleaned(String threadLocalAfter) {
        return "無 Debug 資訊".equals(threadLocalAfter);
    }

    private Map<String, Object> summarizeResult(ModeTestResponse<?> result) {
        Map<String, Object> summary = new HashMap<>();
        summary.put("success", result.getSuccess());
        summary.put("executionTime", result.getExecutionTime());
        summary.put("dataCount", result.getCount());
        summary.put("hasRemovedConditions", result.getRemovedConditions() != null && !result.getRemovedConditions().isEmpty());
        summary.put("conditionStats", result.getConditionStats());
        return summary;
    }
}
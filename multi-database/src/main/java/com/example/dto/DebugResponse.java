package com.example.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Debug 功能的 API 回應封裝
 *
 * 包含查詢結果和詳細的 debug 資訊
 */
@Data
public class DebugResponse<T> {

    /**
     * 操作是否成功
     */
    private boolean success;

    /**
     * 回應訊息
     */
    private String message;

    /**
     * 實際的查詢結果資料
     */
    private T data;

    /**
     * Debug 相關資訊
     */
    private DebugInfo debugInfo;

    /**
     * 總執行時間 (ms)
     */
    private long executionTime;

    /**
     * 建構成功回應
     */
    public static <T> DebugResponse<T> success(T data, String message) {
        DebugResponse<T> response = new DebugResponse<>();
        response.setSuccess(true);
        response.setData(data);
        response.setMessage(message);
        return response;
    }

    /**
     * 建構失敗回應
     */
    public static <T> DebugResponse<T> error(String message) {
        DebugResponse<T> response = new DebugResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        return response;
    }

    /**
     * Debug 資訊詳細內容
     */
    @Data
    public static class DebugInfo {

        /**
         * 原始 SQL（從檔案載入或 native SQL）
         */
        private String originalSql;

        /**
         * 處理動態條件後的 SQL
         */
        private String processedSql;

        /**
         * 最終執行的 SQL（參數已綁定）
         */
        private String finalSql;

        /**
         * 使用的 SQL 檔案名稱
         */
        private String sqlFileName;

        /**
         * 輸入的查詢參數
         */
        private Map<String, Object> inputParams;

        /**
         * 實際綁定到 SQL 的參數
         */
        private Map<String, Object> boundParams;

        /**
         * 啟用的動態條件列表
         */
        private List<String> enabledConditions;

        /**
         * 停用的動態條件列表
         */
        private List<String> disabledConditions;

        /**
         * SQL 中需要但未提供的參數
         */
        private List<String> missingParams;

        /**
         * 提供但 SQL 中未使用的參數
         */
        private List<String> unusedParams;

        /**
         * 查詢結果筆數
         */
        private int resultCount;

        /**
         * 資料庫查詢執行時間 (ms)
         */
        private long queryExecutionTime;

        /**
         * 使用的資料源名稱
         */
        private String dataSource;

        /**
         * 執行的操作類型 (SELECT, INSERT, UPDATE, DELETE)
         */
        private String operation;

        /**
         * 目標轉換類型（如果有的話）
         */
        private String targetType;

        /**
         * 範例資料（前幾筆原始查詢結果）
         */
        private List<Map<String, Object>> sampleRawData;

        /**
         * 欄位對應資訊
         */
        private List<String> fieldMappings;

        /**
         * 對應警告（如欄位不匹配等）
         */
        private List<String> mappingWarnings;

        /**
         * 是否有錯誤發生
         */
        private boolean hasError;

        /**
         * 錯誤類型
         */
        private String errorType;

        /**
         * 詳細錯誤訊息
         */
        private String errorMessage;

        /**
         * SQL State（如果是資料庫錯誤）
         */
        private String sqlState;

        /**
         * 錯誤代碼（如果是資料庫錯誤）
         */
        private Integer errorCode;

        /**
         * 效能統計資訊
         */
        private PerformanceStats performanceStats;
    }

    /**
     * 效能統計資訊
     */
    @Data
    public static class PerformanceStats {

        /**
         * SQL 解析時間 (ms)
         */
        private long sqlParsingTime;

        /**
         * 動態條件處理時間 (ms)
         */
        private long conditionProcessingTime;

        /**
         * 參數綁定時間 (ms)
         */
        private long parameterBindingTime;

        /**
         * 資料庫執行時間 (ms)
         */
        private long databaseExecutionTime;

        /**
         * 結果轉換時間 (ms)
         */
        private long resultMappingTime;

        /**
         * 總處理時間 (ms)
         */
        private long totalProcessingTime;

        /**
         * 記憶體使用量（MB）
         */
        private double memoryUsage;

        /**
         * 是否使用了快取
         */
        private boolean cacheUsed;

        /**
         * 快取命中資訊
         */
        private String cacheInfo;
    }
}
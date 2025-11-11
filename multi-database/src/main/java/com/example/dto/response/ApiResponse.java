package com.example.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 標準 API 響應包裝器
 * 提供統一的 API 響應格式
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "API 響應")
public class ApiResponse<T> {

    @Schema(description = "是否成功", example = "true", required = true)
    @JsonProperty("success")
    private Boolean success;

    @Schema(description = "響應訊息", example = "操作成功", required = true)
    @JsonProperty("message")
    private String message;

    @Schema(description = "響應數據")
    @JsonProperty("data")
    private T data;

    @Schema(description = "錯誤代碼", example = "USER_NOT_FOUND")
    @JsonProperty("errorCode")
    private String errorCode;

    @Schema(description = "錯誤詳情")
    @JsonProperty("errorDetails")
    private List<String> errorDetails;

    @Schema(description = "時間戳", example = "2024-01-15T10:30:00", required = true)
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;

    @Schema(description = "請求 ID", example = "req-123456")
    @JsonProperty("requestId")
    private String requestId;

    @Schema(description = "執行時間（毫秒）", example = "150")
    @JsonProperty("executionTime")
    private Long executionTime;

    @Schema(description = "分頁信息")
    @JsonProperty("pagination")
    private PaginationInfo pagination;

    @Schema(description = "元數據")
    @JsonProperty("metadata")
    private Map<String, Object> metadata;

    /**
     * 分頁信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "分頁信息")
    public static class PaginationInfo {
        @Schema(description = "當前頁碼", example = "0")
        @JsonProperty("currentPage")
        private Integer currentPage;

        @Schema(description = "每頁大小", example = "20")
        @JsonProperty("pageSize")
        private Integer pageSize;

        @Schema(description = "總記錄數", example = "150")
        @JsonProperty("totalElements")
        private Long totalElements;

        @Schema(description = "總頁數", example = "8")
        @JsonProperty("totalPages")
        private Integer totalPages;

        @Schema(description = "是否為第一頁", example = "true")
        @JsonProperty("isFirst")
        private Boolean isFirst;

        @Schema(description = "是否為最後一頁", example = "false")
        @JsonProperty("isLast")
        private Boolean isLast;

        @Schema(description = "是否有下一頁", example = "true")
        @JsonProperty("hasNext")
        private Boolean hasNext;

        @Schema(description = "是否有上一頁", example = "false")
        @JsonProperty("hasPrevious")
        private Boolean hasPrevious;
    }

    /**
     * 創建成功響應
     */
    public static <T> ApiResponse<T> success(T data) {
        return success(data, "操作成功");
    }

    /**
     * 創建成功響應帶訊息
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage(message);
        response.setData(data);
        response.setTimestamp(LocalDateTime.now());
        return response;
    }

    /**
     * 創建成功響應帶分頁
     */
    public static <T> ApiResponse<T> success(T data, String message, PaginationInfo pagination) {
        ApiResponse<T> response = success(data, message);
        response.setPagination(pagination);
        return response;
    }

    /**
     * 創建錯誤響應
     */
    public static <T> ApiResponse<T> error(String message) {
        return error(message, null, null);
    }

    /**
     * 創建錯誤響應帶錯誤代碼
     */
    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return error(message, errorCode, null);
    }

    /**
     * 創建錯誤響應帶詳情
     */
    public static <T> ApiResponse<T> error(String message, String errorCode, List<String> errorDetails) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setErrorCode(errorCode);
        response.setErrorDetails(errorDetails);
        response.setTimestamp(LocalDateTime.now());
        return response;
    }

    /**
     * 創建驗證錯誤響應
     */
    public static <T> ApiResponse<T> validationError(List<String> errors) {
        return error("請求參數驗證失敗", "VALIDATION_ERROR", errors);
    }

    /**
     * 創建未找到錯誤響應
     */
    public static <T> ApiResponse<T> notFound(String resource) {
        return error(resource + " 不存在", "NOT_FOUND");
    }

    /**
     * 創建未授權錯誤響應
     */
    public static <T> ApiResponse<T> unauthorized() {
        return error("未授權訪問", "UNAUTHORIZED");
    }

    /**
     * 創建禁止訪問錯誤響應
     */
    public static <T> ApiResponse<T> forbidden() {
        return error("禁止訪問", "FORBIDDEN");
    }

    /**
     * 創建內部錯誤響應
     */
    public static <T> ApiResponse<T> internalError() {
        return error("內部服務錯誤", "INTERNAL_ERROR");
    }

    /**
     * 設置請求 ID
     */
    public ApiResponse<T> withRequestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    /**
     * 設置執行時間
     */
    public ApiResponse<T> withExecutionTime(Long executionTime) {
        this.executionTime = executionTime;
        return this;
    }

    /**
     * 設置元數據
     */
    public ApiResponse<T> withMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
        return this;
    }

    /**
     * 添加元數據項
     */
    public ApiResponse<T> addMetadata(String key, Object value) {
        if (this.metadata == null) {
            this.metadata = new java.util.HashMap<>();
        }
        this.metadata.put(key, value);
        return this;
    }

    /**
     * 創建分頁信息
     */
    public static PaginationInfo createPagination(int currentPage, int pageSize, long totalElements) {
        int totalPages = (int) Math.ceil((double) totalElements / pageSize);
        boolean isFirst = currentPage == 0;
        boolean isLast = currentPage >= totalPages - 1;
        boolean hasNext = currentPage < totalPages - 1;
        boolean hasPrevious = currentPage > 0;

        return new PaginationInfo(
            currentPage, pageSize, totalElements, totalPages,
            isFirst, isLast, hasNext, hasPrevious
        );
    }
}
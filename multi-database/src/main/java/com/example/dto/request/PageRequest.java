package com.example.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * 分頁請求 DTO
 * 標準化分頁查詢參數
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分頁請求參數")
public class PageRequest {

    @Min(value = 0, message = "頁碼不能小於0")
    @Schema(description = "頁碼（從0開始）", example = "0", defaultValue = "0")
    @JsonProperty("page")
    private Integer page = 0;

    @Min(value = 1, message = "每頁大小不能小於1")
    @Max(value = 1000, message = "每頁大小不能超過1000")
    @Schema(description = "每頁記錄數", example = "20", defaultValue = "20")
    @JsonProperty("size")
    private Integer size = 20;

    @Size(max = 100, message = "排序字段長度不能超過100字符")
    @Pattern(regexp = "^[a-zA-Z_][a-zA-Z0-9_]*$", message = "排序字段格式不正確")
    @Schema(description = "排序字段", example = "createdAt")
    @JsonProperty("sortBy")
    private String sortBy = "id";

    @Pattern(regexp = "^(ASC|DESC|asc|desc)$", message = "排序方向只能是 ASC 或 DESC")
    @Schema(description = "排序方向", example = "DESC", allowableValues = {"ASC", "DESC", "asc", "desc"})
    @JsonProperty("sortDirection")
    private String sortDirection = "DESC";

    /**
     * 計算偏移量
     */
    public int getOffset() {
        return page * size;
    }

    /**
     * 獲取標準化的排序方向
     */
    public String getNormalizedSortDirection() {
        return sortDirection != null ? sortDirection.toUpperCase() : "DESC";
    }

    /**
     * 獲取安全的排序字段（防止 SQL 注入）
     */
    public String getSafeSortBy() {
        if (sortBy == null || sortBy.trim().isEmpty()) {
            return "id";
        }

        // 只允許字母、數字和下劃線，且必須以字母或下劃線開頭
        String cleanSortBy = sortBy.trim();
        if (cleanSortBy.matches("^[a-zA-Z_][a-zA-Z0-9_]*$")) {
            return cleanSortBy;
        }

        return "id"; // 默認回退到 id
    }

    /**
     * 構建 ORDER BY 子句
     */
    public String buildOrderByClause() {
        return getSafeSortBy() + " " + getNormalizedSortDirection();
    }

    /**
     * 驗證分頁參數
     */
    public boolean isValid() {
        return page != null && page >= 0 &&
               size != null && size > 0 && size <= 1000;
    }

    /**
     * 創建下一頁請求
     */
    public PageRequest nextPage() {
        return new PageRequest(page + 1, size, sortBy, sortDirection);
    }

    /**
     * 創建上一頁請求
     */
    public PageRequest previousPage() {
        if (page > 0) {
            return new PageRequest(page - 1, size, sortBy, sortDirection);
        }
        return this;
    }

    /**
     * 檢查是否為第一頁
     */
    public boolean isFirstPage() {
        return page == 0;
    }

    /**
     * 創建默認分頁請求
     */
    public static PageRequest defaultRequest() {
        return new PageRequest(0, 20, "id", "DESC");
    }

    /**
     * 創建指定大小的分頁請求
     */
    public static PageRequest ofSize(int size) {
        return new PageRequest(0, size, "id", "DESC");
    }

    /**
     * 創建指定頁碼和大小的分頁請求
     */
    public static PageRequest of(int page, int size) {
        return new PageRequest(page, size, "id", "DESC");
    }

    /**
     * 創建完整的分頁請求
     */
    public static PageRequest of(int page, int size, String sortBy, String sortDirection) {
        return new PageRequest(page, size, sortBy, sortDirection);
    }
}
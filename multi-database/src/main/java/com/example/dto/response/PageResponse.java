package com.example.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * 分頁響應包裝器
 * 專門用於分頁查詢結果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "分頁響應")
public class PageResponse<T> {

    @Schema(description = "數據列表", required = true)
    @JsonProperty("content")
    private List<T> content;

    @Schema(description = "當前頁碼", example = "0", required = true)
    @JsonProperty("page")
    private Integer page;

    @Schema(description = "每頁大小", example = "20", required = true)
    @JsonProperty("size")
    private Integer size;

    @Schema(description = "總記錄數", example = "150", required = true)
    @JsonProperty("totalElements")
    private Long totalElements;

    @Schema(description = "總頁數", example = "8", required = true)
    @JsonProperty("totalPages")
    private Integer totalPages;

    @Schema(description = "是否為第一頁", example = "true")
    @JsonProperty("first")
    private Boolean first;

    @Schema(description = "是否為最後一頁", example = "false")
    @JsonProperty("last")
    private Boolean last;

    @Schema(description = "當前頁記錄數", example = "20")
    @JsonProperty("numberOfElements")
    private Integer numberOfElements;

    @Schema(description = "是否為空頁", example = "false")
    @JsonProperty("empty")
    private Boolean empty;

    @Schema(description = "排序信息")
    @JsonProperty("sort")
    private SortInfo sort;

    /**
     * 排序信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "排序信息")
    public static class SortInfo {
        @Schema(description = "排序字段", example = "createdAt")
        @JsonProperty("sortBy")
        private String sortBy;

        @Schema(description = "排序方向", example = "DESC")
        @JsonProperty("direction")
        private String direction;

        @Schema(description = "是否已排序", example = "true")
        @JsonProperty("sorted")
        private Boolean sorted;
    }

    /**
     * 創建分頁響應
     */
    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = (int) Math.ceil((double) totalElements / size);
        boolean first = page == 0;
        boolean last = page >= totalPages - 1;
        int numberOfElements = content.size();
        boolean empty = content.isEmpty();

        return new PageResponse<>(
            content, page, size, totalElements, totalPages,
            first, last, numberOfElements, empty, null
        );
    }

    /**
     * 創建帶排序的分頁響應
     */
    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements,
                                        String sortBy, String direction) {
        PageResponse<T> response = of(content, page, size, totalElements);
        response.setSort(new SortInfo(sortBy, direction, true));
        return response;
    }

    /**
     * 創建空分頁響應
     */
    public static <T> PageResponse<T> empty(int page, int size) {
        return of(List.of(), page, size, 0L);
    }

    /**
     * 檢查是否有下一頁
     */
    public boolean hasNext() {
        return !last;
    }

    /**
     * 檢查是否有上一頁
     */
    public boolean hasPrevious() {
        return !first;
    }

    /**
     * 獲取下一頁頁碼
     */
    public Integer getNextPage() {
        return hasNext() ? page + 1 : null;
    }

    /**
     * 獲取上一頁頁碼
     */
    public Integer getPreviousPage() {
        return hasPrevious() ? page - 1 : null;
    }

    /**
     * 轉換為 ApiResponse
     */
    public ApiResponse<List<T>> toApiResponse() {
        return toApiResponse("查詢成功");
    }

    /**
     * 轉換為帶訊息的 ApiResponse
     */
    public ApiResponse<List<T>> toApiResponse(String message) {
        ApiResponse.PaginationInfo pagination = new ApiResponse.PaginationInfo(
            page, size, totalElements, totalPages,
            first, last, hasNext(), hasPrevious()
        );

        return ApiResponse.success(content, message, pagination);
    }

    /**
     * 映射內容類型
     */
    public <R> PageResponse<R> map(java.util.function.Function<T, R> mapper) {
        List<R> mappedContent = content.stream()
            .map(mapper)
            .collect(java.util.stream.Collectors.toList());

        PageResponse<R> response = new PageResponse<>();
        response.setContent(mappedContent);
        response.setPage(page);
        response.setSize(size);
        response.setTotalElements(totalElements);
        response.setTotalPages(totalPages);
        response.setFirst(first);
        response.setLast(last);
        response.setNumberOfElements(mappedContent.size());
        response.setEmpty(mappedContent.isEmpty());
        response.setSort(sort);

        return response;
    }
}
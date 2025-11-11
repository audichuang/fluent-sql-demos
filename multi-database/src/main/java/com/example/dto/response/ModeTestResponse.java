package com.example.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 模式測試響應 DTO
 * 包含測試結果和詳細的模式處理資訊
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "模式測試響應")
public class ModeTestResponse<T> {

    @Schema(description = "是否成功")
    @JsonProperty("success")
    private Boolean success;

    @Schema(description = "響應訊息")
    @JsonProperty("message")
    private String message;

    @Schema(description = "測試模式")
    @JsonProperty("mode")
    private String mode;

    @Schema(description = "執行時間戳")
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;

    // === 核心測試結果 ===

    @Schema(description = "查詢結果資料")
    @JsonProperty("data")
    private T data;

    @Schema(description = "結果筆數")
    @JsonProperty("count")
    private Long count;

    @Schema(description = "執行時間（毫秒）")
    @JsonProperty("executionTime")
    private Long executionTime;

    // === SQL 處理詳情 ===

    @Schema(description = "原始 SQL")
    @JsonProperty("originalSql")
    private String originalSql;

    @Schema(description = "處理後 SQL")
    @JsonProperty("processedSql")
    private String processedSql;

    @Schema(description = "最終執行 SQL")
    @JsonProperty("finalSql")
    private String finalSql;

    // === 參數處理詳情 ===

    @Schema(description = "輸入參數")
    @JsonProperty("inputParameters")
    private Map<String, Object> inputParameters;

    @Schema(description = "處理後參數")
    @JsonProperty("processedParameters")
    private Map<String, Object> processedParameters;

    @Schema(description = "遮罩後參數（用於日誌）")
    @JsonProperty("maskedParameters")
    private Map<String, Object> maskedParameters;

    // === 條件處理分析 ===

    @Schema(description = "移除的條件列表")
    @JsonProperty("removedConditions")
    private List<String> removedConditions;

    @Schema(description = "保留的條件列表")
    @JsonProperty("retainedConditions")
    private List<String> retainedConditions;

    @Schema(description = "條件處理統計")
    @JsonProperty("conditionStats")
    private ConditionStats conditionStats;

    // === ThreadLocal 測試 ===

    @Schema(description = "ThreadLocal 清理前狀態")
    @JsonProperty("threadLocalBefore")
    private String threadLocalBefore;

    @Schema(description = "ThreadLocal 清理後狀態")
    @JsonProperty("threadLocalAfter")
    private String threadLocalAfter;

    @Schema(description = "ThreadLocal 是否正確清理")
    @JsonProperty("threadLocalCleaned")
    private Boolean threadLocalCleaned;

    // === 錯誤資訊 ===

    @Schema(description = "錯誤代碼")
    @JsonProperty("errorCode")
    private String errorCode;

    @Schema(description = "錯誤詳情")
    @JsonProperty("errorDetails")
    private String errorDetails;

    /**
     * 條件處理統計
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConditionStats {
        @Schema(description = "總條件數")
        private Integer totalConditions;

        @Schema(description = "移除條件數")
        private Integer removedCount;

        @Schema(description = "保留條件數")
        private Integer retainedCount;

        @Schema(description = "空字串條件數")
        private Integer emptyStringCount;

        @Schema(description = "null 條件數")
        private Integer nullConditionCount;

        @Schema(description = "空陣列條件數")
        private Integer emptyArrayCount;

        @Schema(description = "處理效率（保留比例）")
        private Double efficiency;
    }

    /**
     * 建立成功響應
     */
    public static <T> ModeTestResponse<T> success(String mode, T data, String message) {
        return ModeTestResponse.<T>builder()
                .success(true)
                .mode(mode)
                .data(data)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * 建立失敗響應
     */
    public static <T> ModeTestResponse<T> error(String mode, String message, String errorCode) {
        return ModeTestResponse.<T>builder()
                .success(false)
                .mode(mode)
                .message(message)
                .errorCode(errorCode)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * 建立模式比較響應
     */
    public static <T> ModeTestResponse<T> comparison(String mode, T data,
                                                   List<String> removedConditions,
                                                   List<String> retainedConditions) {
        ConditionStats stats = ConditionStats.builder()
                .totalConditions((removedConditions != null ? removedConditions.size() : 0) +
                               (retainedConditions != null ? retainedConditions.size() : 0))
                .removedCount(removedConditions != null ? removedConditions.size() : 0)
                .retainedCount(retainedConditions != null ? retainedConditions.size() : 0)
                .efficiency(calculateEfficiency(removedConditions, retainedConditions))
                .build();

        return ModeTestResponse.<T>builder()
                .success(true)
                .mode(mode)
                .data(data)
                .removedConditions(removedConditions)
                .retainedConditions(retainedConditions)
                .conditionStats(stats)
                .timestamp(LocalDateTime.now())
                .build();
    }

    private static Double calculateEfficiency(List<String> removed, List<String> retained) {
        int total = (removed != null ? removed.size() : 0) + (retained != null ? retained.size() : 0);
        if (total == 0) return 100.0;
        return (double) (retained != null ? retained.size() : 0) / total * 100.0;
    }

    /**
     * 檢查響應是否成功
     */
    public boolean isSuccess() {
        return success != null && success;
    }

    /**
     * 檢查是否有資料
     */
    public boolean hasData() {
        return data != null;
    }

    /**
     * 檢查是否有執行時間資訊
     */
    public boolean hasPerformanceInfo() {
        return executionTime != null && executionTime > 0;
    }

    /**
     * 取得條件處理效率百分比
     */
    public String getEfficiencyPercentage() {
        if (conditionStats == null || conditionStats.getEfficiency() == null) {
            return "N/A";
        }
        return String.format("%.1f%%", conditionStats.getEfficiency());
    }
}
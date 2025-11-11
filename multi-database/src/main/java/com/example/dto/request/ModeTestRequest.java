package com.example.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 模式測試請求 DTO
 * 用於測試不同模式下的條件處理行為
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "模式測試請求")
public class ModeTestRequest {

    @Schema(description = "測試模式", example = "ENHANCED", allowableValues = {"DEFAULT", "ENHANCED", "LEGACY"})
    @NotNull(message = "測試模式不能為空")
    private String mode;

    // === 字串參數測試 ===

    @Schema(description = "用戶名稱（測試空字串處理）", example = "john")
    @JsonProperty("username")
    private String username;

    @Schema(description = "Email（測試 null 處理）", example = "john@example.com")
    @JsonProperty("email")
    private String email;

    @Schema(description = "用戶名稱模糊查詢", example = "%john%")
    @JsonProperty("nameLike")
    private String nameLike;

    // === 數值參數測試 ===

    @Schema(description = "最小年齡", example = "18")
    @JsonProperty("minAge")
    @Min(value = 0, message = "年齡不能小於0")
    private Integer minAge;

    @Schema(description = "最大年齡", example = "65")
    @JsonProperty("maxAge")
    private Integer maxAge;

    @Schema(description = "用戶ID", example = "1")
    @JsonProperty("userId")
    private Long userId;

    // === 布林參數測試 ===

    @Schema(description = "是否啟用", example = "true")
    @JsonProperty("isActive")
    private Boolean isActive;

    // === 日期參數測試 ===

    @Schema(description = "建立日期起始", example = "2024-01-01")
    @JsonProperty("startDate")
    private LocalDate startDate;

    @Schema(description = "建立日期結束", example = "2024-12-31")
    @JsonProperty("endDate")
    private LocalDate endDate;

    // === 陣列參數測試 ===

    @Schema(description = "用戶ID列表（測試空陣列處理）", example = "[1, 2, 3]")
    @JsonProperty("userIds")
    private List<Long> userIds;

    @Schema(description = "狀態列表", example = "[\"ACTIVE\", \"INACTIVE\"]")
    @JsonProperty("statusList")
    private List<String> statusList;

    // === 特殊條件測試 ===

    @Schema(description = "檢查 email 是否為 NULL", example = "true")
    @JsonProperty("checkEmailNull")
    private Boolean checkEmailNull;

    @Schema(description = "檢查 email 是否不為 NULL", example = "true")
    @JsonProperty("checkEmailNotNull")
    private Boolean checkEmailNotNull;

    // === 分頁和排序 ===

    @Schema(description = "頁碼", example = "0")
    @JsonProperty("page")
    @Builder.Default
    private Integer page = 0;

    @Schema(description = "每頁大小", example = "20")
    @JsonProperty("size")
    @Builder.Default
    private Integer size = 20;

    @Schema(description = "排序欄位", example = "user_id ASC")
    @JsonProperty("orderBy")
    private String orderBy;

    // === 動態參數 ===

    @Schema(description = "額外動態參數")
    @JsonProperty("dynamicParams")
    private Map<String, Object> dynamicParams;

    /**
     * 檢查是否為有效的測試請求
     */
    public boolean isValid() {
        return mode != null &&
               (mode.equals("DEFAULT") || mode.equals("ENHANCED") || mode.equals("LEGACY"));
    }

    /**
     * 檢查是否包含空值參數（用於測試不同模式的處理）
     */
    public boolean hasEmptyParameters() {
        return (username != null && username.trim().isEmpty()) ||
               (email != null && email.trim().isEmpty()) ||
               (nameLike != null && nameLike.trim().isEmpty()) ||
               (userIds != null && userIds.isEmpty()) ||
               (statusList != null && statusList.isEmpty());
    }

    /**
     * 檢查是否包含 null 參數
     */
    public boolean hasNullParameters() {
        return username == null || email == null || minAge == null ||
               maxAge == null || isActive == null || startDate == null ||
               endDate == null || userIds == null || statusList == null;
    }

    /**
     * 取得所有非空參數數量
     */
    public int getValidParameterCount() {
        int count = 0;
        if (username != null && !username.trim().isEmpty()) count++;
        if (email != null && !email.trim().isEmpty()) count++;
        if (nameLike != null && !nameLike.trim().isEmpty()) count++;
        if (minAge != null) count++;
        if (maxAge != null) count++;
        if (userId != null) count++;
        if (isActive != null) count++;
        if (startDate != null) count++;
        if (endDate != null) count++;
        if (userIds != null && !userIds.isEmpty()) count++;
        if (statusList != null && !statusList.isEmpty()) count++;
        if (checkEmailNull != null) count++;
        if (checkEmailNotNull != null) count++;
        return count;
    }

    /**
     * 建立測試用的預設請求
     */
    public static ModeTestRequest createDefault() {
        return ModeTestRequest.builder()
                .mode("DEFAULT")
                .page(0)
                .size(20)
                .build();
    }

    /**
     * 建立測試用的增強模式請求
     */
    public static ModeTestRequest createEnhanced() {
        return ModeTestRequest.builder()
                .mode("ENHANCED")
                .page(0)
                .size(20)
                .build();
    }

    /**
     * 建立測試用的舊版模式請求
     */
    public static ModeTestRequest createLegacy() {
        return ModeTestRequest.builder()
                .mode("LEGACY")
                .page(0)
                .size(20)
                .build();
    }
}
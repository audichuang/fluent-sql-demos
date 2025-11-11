package com.example.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * 用戶搜索請求 DTO
 * 支持複雜的動態查詢條件
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用戶搜索請求")
public class UserSearchRequest {

    @Size(max = 50, message = "用戶名搜索條件長度不能超過50字符")
    @Schema(description = "用戶名搜索（支持模糊匹配）", example = "john")
    @JsonProperty("username")
    private String username;

    @Size(max = 100, message = "郵箱搜索條件長度不能超過100字符")
    @Schema(description = "郵箱搜索（支持模糊匹配）", example = "john@")
    @JsonProperty("email")
    private String email;

    @Size(max = 100, message = "全名搜索條件長度不能超過100字符")
    @Schema(description = "全名搜索（支持模糊匹配）", example = "John")
    @JsonProperty("fullName")
    private String fullName;

    @Min(value = 0, message = "最小年齡不能小於0")
    @Max(value = 120, message = "最小年齡不能大於120")
    @Schema(description = "最小年齡", example = "18")
    @JsonProperty("minAge")
    private Integer minAge;

    @Min(value = 0, message = "最大年齡不能小於0")
    @Max(value = 120, message = "最大年齡不能大於120")
    @Schema(description = "最大年齡", example = "65")
    @JsonProperty("maxAge")
    private Integer maxAge;

    @Schema(description = "是否活躍", example = "true")
    @JsonProperty("isActive")
    private Boolean isActive;

    @DecimalMin(value = "0.00", message = "最小餘額不能為負數")
    @Schema(description = "最小餘額", example = "100.00")
    @JsonProperty("minBalance")
    private BigDecimal minBalance;

    @DecimalMin(value = "0.00", message = "最大餘額不能為負數")
    @Schema(description = "最大餘額", example = "10000.00")
    @JsonProperty("maxBalance")
    private BigDecimal maxBalance;

    @Schema(description = "創建日期開始", example = "2023-01-01")
    @JsonProperty("createdAfter")
    private LocalDate createdAfter;

    @Schema(description = "創建日期結束", example = "2023-12-31")
    @JsonProperty("createdBefore")
    private LocalDate createdBefore;

    @Size(max = 100, message = "城市搜索條件長度不能超過100字符")
    @Schema(description = "城市搜索", example = "台北")
    @JsonProperty("city")
    private String city;

    @Size(max = 50, message = "國家搜索條件長度不能超過50字符")
    @Schema(description = "國家搜索", example = "台灣")
    @JsonProperty("country")
    private String country;

    @Size(max = 20, message = "電話號碼搜索條件長度不能超過20字符")
    @Schema(description = "電話號碼搜索（支持模糊匹配）", example = "912")
    @JsonProperty("phoneNumber")
    private String phoneNumber;

    @Schema(description = "生日開始", example = "1990-01-01")
    @JsonProperty("birthDateAfter")
    private LocalDate birthDateAfter;

    @Schema(description = "生日結束", example = "2000-12-31")
    @JsonProperty("birthDateBefore")
    private LocalDate birthDateBefore;

    @Size(max = 100, message = "個人簡介搜索條件長度不能超過100字符")
    @Schema(description = "個人簡介搜索（支持模糊匹配）", example = "工程師")
    @JsonProperty("bio")
    private String bio;

    /**
     * 驗證搜索條件邏輯
     */
    @AssertTrue(message = "最小年齡不能大於最大年齡")
    public boolean isAgeRangeValid() {
        if (minAge != null && maxAge != null) {
            return minAge <= maxAge;
        }
        return true;
    }

    @AssertTrue(message = "最小餘額不能大於最大餘額")
    public boolean isBalanceRangeValid() {
        if (minBalance != null && maxBalance != null) {
            return minBalance.compareTo(maxBalance) <= 0;
        }
        return true;
    }

    @AssertTrue(message = "創建開始日期不能晚於結束日期")
    public boolean isCreatedDateRangeValid() {
        if (createdAfter != null && createdBefore != null) {
            return !createdAfter.isAfter(createdBefore);
        }
        return true;
    }

    @AssertTrue(message = "生日開始日期不能晚於結束日期")
    public boolean isBirthDateRangeValid() {
        if (birthDateAfter != null && birthDateBefore != null) {
            return !birthDateAfter.isAfter(birthDateBefore);
        }
        return true;
    }

    /**
     * 檢查是否有任何搜索條件
     */
    public boolean hasAnySearchCriteria() {
        return username != null || email != null || fullName != null ||
               minAge != null || maxAge != null || isActive != null ||
               minBalance != null || maxBalance != null ||
               createdAfter != null || createdBefore != null ||
               city != null || country != null || phoneNumber != null ||
               birthDateAfter != null || birthDateBefore != null || bio != null;
    }

    /**
     * 轉換為 FluentSQL 參數 Map
     */
    public Map<String, Object> toFluentSqlParams() {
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
        if (city != null && !city.trim().isEmpty()) {
            params.put("city", city.trim());
        }
        if (country != null && !country.trim().isEmpty()) {
            params.put("country", country.trim());
        }
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            params.put("phoneNumber", "%" + phoneNumber.trim() + "%");
        }
        if (birthDateAfter != null) params.put("birthDateAfter", birthDateAfter);
        if (birthDateBefore != null) params.put("birthDateBefore", birthDateBefore);
        if (bio != null && !bio.trim().isEmpty()) {
            params.put("bio", "%" + bio.trim() + "%");
        }

        return params;
    }

    /**
     * 清理搜索輸入
     */
    public void sanitizeInput() {
        if (username != null) username = username.trim();
        if (email != null) email = email.trim();
        if (fullName != null) fullName = fullName.trim();
        if (city != null) city = city.trim();
        if (country != null) country = country.trim();
        if (phoneNumber != null) phoneNumber = phoneNumber.trim();
        if (bio != null) bio = bio.trim();
    }
}
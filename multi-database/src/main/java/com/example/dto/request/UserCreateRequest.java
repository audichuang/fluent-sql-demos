package com.example.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 用戶創建請求 DTO
 * 包含所有必要的驗證規則和 API 文檔註解
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用戶創建請求")
public class UserCreateRequest {

    @NotBlank(message = "用戶名不能為空")
    @Size(min = 3, max = 50, message = "用戶名長度必須在3-50字符之間")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用戶名只能包含字母、數字和下劃線")
    @Schema(description = "用戶名", example = "john_doe", required = true)
    @JsonProperty("username")
    private String username;

    @NotBlank(message = "郵箱不能為空")
    @Email(message = "郵箱格式不正確")
    @Size(max = 100, message = "郵箱長度不能超過100字符")
    @Schema(description = "郵箱地址", example = "john.doe@example.com", required = true)
    @JsonProperty("email")
    private String email;

    @NotBlank(message = "全名不能為空")
    @Size(min = 2, max = 100, message = "全名長度必須在2-100字符之間")
    @Schema(description = "用戶全名", example = "John Doe", required = true)
    @JsonProperty("fullName")
    private String fullName;

    @NotNull(message = "年齡不能為空")
    @Min(value = 18, message = "年齡不能小於18歲")
    @Max(value = 120, message = "年齡不能大於120歲")
    @Schema(description = "用戶年齡", example = "25", required = true)
    @JsonProperty("age")
    private Integer age;

    @Schema(description = "用戶是否活躍", example = "true", defaultValue = "true")
    @JsonProperty("isActive")
    private Boolean isActive = true;

    @DecimalMin(value = "0.00", message = "餘額不能為負數")
    @Digits(integer = 10, fraction = 2, message = "餘額格式不正確")
    @Schema(description = "用戶餘額", example = "1000.00")
    @JsonProperty("balance")
    private BigDecimal balance;

    @Size(max = 20, message = "電話號碼長度不能超過20字符")
    @Pattern(regexp = "^[\\d+\\-\\s()]*$", message = "電話號碼格式不正確")
    @Schema(description = "電話號碼", example = "+886-912-345-678")
    @JsonProperty("phoneNumber")
    private String phoneNumber;

    @Past(message = "生日必須是過去的日期")
    @Schema(description = "生日", example = "1990-01-15")
    @JsonProperty("dateOfBirth")
    private LocalDate dateOfBirth;

    @Size(max = 100, message = "城市名稱長度不能超過100字符")
    @Schema(description = "城市", example = "台北市")
    @JsonProperty("city")
    private String city;

    @Size(max = 50, message = "國家名稱長度不能超過50字符")
    @Schema(description = "國家", example = "台灣")
    @JsonProperty("country")
    private String country;

    @Size(max = 500, message = "個人簡介長度不能超過500字符")
    @Schema(description = "個人簡介", example = "這是用戶的個人簡介")
    @JsonProperty("bio")
    private String bio;

    /**
     * 驗證用戶輸入邏輯
     */
    public boolean isValidInput() {
        if (username == null || username.trim().isEmpty()) return false;
        if (email == null || email.trim().isEmpty()) return false;
        if (fullName == null || fullName.trim().isEmpty()) return false;
        if (age == null || age < 18) return false;
        if (balance != null && balance.compareTo(BigDecimal.ZERO) < 0) return false;
        return true;
    }

    /**
     * 清理用戶輸入
     */
    public void sanitizeInput() {
        if (username != null) username = username.trim().toLowerCase();
        if (email != null) email = email.trim().toLowerCase();
        if (fullName != null) fullName = fullName.trim();
        if (phoneNumber != null) phoneNumber = phoneNumber.trim();
        if (city != null) city = city.trim();
        if (country != null) country = country.trim();
        if (bio != null) bio = bio.trim();
    }
}
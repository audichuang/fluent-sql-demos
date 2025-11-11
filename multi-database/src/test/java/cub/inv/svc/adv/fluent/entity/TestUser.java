package io.github.audichuang.fluentsql.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 測試用使用者實體
 * 用於驗證 Map→VO 轉換功能
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestUser {

    @JsonProperty("user_id")
    private Long id;

    @JsonAlias({"user_name", "username", "name"})
    private String name;

    @JsonProperty("email_address")
    private String email;

    @JsonProperty("age_years")
    private Integer age;

    @JsonProperty("is_active")
    private Boolean active;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

    // 測試陣列類型轉換
    @JsonProperty("roles")
    private List<String> roles;

    // 測試巢狀物件
    @JsonProperty("profile")
    private UserProfile profile;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserProfile {
        private String firstName;
        private String lastName;
        private String phone;
    }
}
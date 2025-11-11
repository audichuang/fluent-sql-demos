package com.example.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Test User entity matching test_users table structure
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestUser {

    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("user_name")
    private String username;

    @JsonProperty("email_address")
    private String email;

    @JsonProperty("full_name")
    private String fullName;

    @JsonProperty("age_years")
    private Integer age;

    @JsonProperty("is_active")
    private Boolean isActive;

    @JsonProperty("balance")
    private BigDecimal balance;

    @JsonProperty("phone_number")
    private String phoneNumber;

    @JsonProperty("date_of_birth")
    private LocalDate dateOfBirth;

    @JsonProperty("city")
    private String city;

    @JsonProperty("country")
    private String country;

    @JsonProperty("bio")
    private String bio;

    @JsonProperty("created_at")
    private String createdAt;

    @JsonProperty("updated_at")
    private String updatedAt;
}
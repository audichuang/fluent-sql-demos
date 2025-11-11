package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 使用者實體
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", length = 50, nullable = false, unique = true)
    private String username;

    @Column(name = "email", length = 100, nullable = false)
    private String email;

    @Column(name = "full_name", length = 100)
    @JsonProperty("full_name")
    private String fullName;

    @Column(name = "age")
    private Integer age;

    @Column(name = "is_active", nullable = false)
    @JsonProperty("is_active")
    private Boolean isActive;

    @Column(name = "balance")
    private Double balance;

    @Column(name = "created_at", nullable = false)
    @JsonProperty("created_at")
    private String createdAt;

    @Column(name = "updated_at")
    @JsonProperty("updated_at")
    private String updatedAt;

    @Column(name = "description", length = 65535)
    private String description;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now().toString();
        if (isActive == null) {
            isActive = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now().toString();
    }
}
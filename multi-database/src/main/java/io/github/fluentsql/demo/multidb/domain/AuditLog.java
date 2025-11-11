package io.github.fluentsql.demo.multidb.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AuditLog domain model for Oracle database
 *
 * Demonstrates Jackson-based Map to VO conversion with @JsonProperty
 * for snake_case to camelCase mapping.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @JsonProperty("log_id")
    private Long logId;

    @JsonProperty("operation")
    private String operation;

    @JsonProperty("details")
    private String details;

    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("account_id")
    private Long accountId;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}

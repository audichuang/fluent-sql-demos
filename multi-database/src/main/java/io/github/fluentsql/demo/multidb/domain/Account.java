package io.github.fluentsql.demo.multidb.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Account domain model
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @JsonProperty("account_id")
    private Long accountId;

    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("account_number")
    private String accountNumber;

    @JsonProperty("balance")
    private BigDecimal balance;

    @JsonProperty("account_type")
    private String accountType;

    @JsonProperty("is_active")
    private Boolean isActive;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}

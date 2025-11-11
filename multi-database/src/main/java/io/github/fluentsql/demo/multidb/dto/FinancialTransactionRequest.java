package io.github.fluentsql.demo.multidb.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for financial transaction processing
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinancialTransactionRequest {
    private Long userId;
    private Long accountId;
    private BigDecimal amount;
    private String description;
}

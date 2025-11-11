package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 訂單詳情 DTO - 複雜多表查詢結果
 *
 * 包含訂單、用戶、商品的聯合查詢資訊
 */
@Data
public class OrderDetailDTO {

    // === 訂單基本資訊 ===
    private Long orderId;
    private String orderNumber;
    private String orderStatus;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private LocalDate orderDate;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // === 用戶資訊 ===
    private Long userId;
    private String username;
    private String userEmail;
    private String fullName;
    private Boolean userActive;
    private BigDecimal userBalance;

    // === 商品資訊 ===
    private Long productId;
    private String productName;
    private String productCode;
    private String category;
    private String manufacturer;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal itemTotal;
    private Boolean productAvailable;
    private Integer stockQuantity;

    // === 計算欄位 ===
    private BigDecimal discount;
    private BigDecimal finalAmount;
    private String orderStatusText;
    private Integer daysSinceOrder;

    // === 商業邏輯欄位 ===
    private Boolean isHighValueOrder;
    private String customerLevel;
    private String fulfillmentStatus;
}
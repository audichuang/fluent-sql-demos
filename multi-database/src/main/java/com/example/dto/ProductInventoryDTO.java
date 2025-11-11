package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品庫存 DTO - 動態商品查詢結果
 *
 * 包含商品基本資訊和庫存狀態
 */
@Data
public class ProductInventoryDTO {

    // === 商品基本資訊 ===
    private Long productId;
    private String productName;
    private String productCode;
    private String description;
    private String category;
    private String manufacturer;
    private BigDecimal price;
    private Boolean isAvailable;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // === 庫存資訊 ===
    private Integer stockQuantity;
    private Integer reservedQuantity;
    private Integer availableQuantity;
    private Integer minStockLevel;
    private Integer maxStockLevel;
    private String stockStatus;

    // === 計算欄位 ===
    private Boolean isLowStock;
    private Boolean isOutOfStock;
    private Boolean isOverstock;
    private Integer daysInStock;
    private BigDecimal totalValue;

    // === 商業邏輯欄位 ===
    private String supplierName;
    private String warehouseLocation;
    private LocalDateTime lastRestockDate;
    private LocalDateTime nextRestockDate;
    private String inventoryAlert;
}
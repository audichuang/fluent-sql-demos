-- 動態商品庫存查詢 SQL
-- 支援複雜的商品搜尋和庫存狀態計算
SELECT
    p.id as product_id,
    p.name as product_name,
    p.code as product_code,
    p.description,
    p.category,
    p.manufacturer,
    p.price,
    p.is_available,
    p.created_at as create_time,
    p.updated_at as update_time,

    -- 庫存資訊
    p.stock_quantity,
    COALESCE(p.reserved_quantity, 0) as reserved_quantity,
    (p.stock_quantity - COALESCE(p.reserved_quantity, 0)) as available_quantity,
    COALESCE(p.min_stock_level, 0) as min_stock_level,
    COALESCE(p.max_stock_level, 9999) as max_stock_level,

    -- 庫存狀態計算
    CASE
        WHEN p.stock_quantity = 0 THEN 'OUT_OF_STOCK'
        WHEN p.stock_quantity <= COALESCE(p.min_stock_level, 0) THEN 'LOW_STOCK'
        WHEN p.stock_quantity >= COALESCE(p.max_stock_level, 9999) THEN 'OVERSTOCK'
        ELSE 'NORMAL'
    END as stock_status,

    -- 布林狀態欄位
    CASE WHEN p.stock_quantity <= COALESCE(p.min_stock_level, 0) THEN true ELSE false END as is_low_stock,
    CASE WHEN p.stock_quantity = 0 THEN true ELSE false END as is_out_of_stock,
    CASE WHEN p.stock_quantity >= COALESCE(p.max_stock_level, 9999) THEN true ELSE false END as is_overstock,

    -- 其他計算欄位
    EXTRACT(DAY FROM (CURRENT_DATE - DATE(p.created_at))) as days_in_stock,
    (p.price * p.stock_quantity) as total_value,

    -- 預設的商業邏輯欄位
    'DefaultSupplier' as supplier_name,
    'MainWarehouse' as warehouse_location,
    p.updated_at as last_restock_date,
    (p.updated_at + INTERVAL '30 days') as next_restock_date,
    CASE
        WHEN p.stock_quantity = 0 THEN '緊急補貨'
        WHEN p.stock_quantity <= COALESCE(p.min_stock_level, 0) THEN '需要補貨'
        ELSE '庫存正常'
    END as inventory_alert

FROM products p
WHERE 1=1
    [AND p.category = :category]
    [AND p.manufacturer = :manufacturer]
    [AND p.is_available = :isAvailable]
    [AND p.name LIKE :productNameLike]
    [AND p.code = :productCode]
    [AND p.stock_quantity >= :minStock]
    [AND p.stock_quantity <= :maxStock]
    [AND p.price >= :minPrice]
    [AND p.price <= :maxPrice]
ORDER BY p.created_at DESC
LIMIT 100
-- 複雜訂單多表查詢 SQL
-- 3表聯查: orders + users + products，包含多個動態條件
SELECT
    -- 訂單基本資訊
    o.id as order_id,
    o.order_number,
    o.status as order_status,
    o.total_amount,
    o.payment_method,
    o.order_date,
    o.created_at as create_time,
    o.updated_at as update_time,

    -- 用戶資訊
    u.id as user_id,
    u.username,
    u.email as user_email,
    u.full_name,
    u.is_active as user_active,
    u.balance as user_balance,

    -- 商品資訊
    p.id as product_id,
    p.name as product_name,
    p.code as product_code,
    p.category,
    p.manufacturer,
    p.price as unit_price,
    oi.quantity,
    (p.price * oi.quantity) as item_total,
    p.is_available as product_available,
    p.stock_quantity,

    -- 計算欄位
    COALESCE(o.discount, 0) as discount,
    (o.total_amount - COALESCE(o.discount, 0)) as final_amount,

    CASE o.status
        WHEN 'PENDING' THEN '待處理'
        WHEN 'CONFIRMED' THEN '已確認'
        WHEN 'SHIPPED' THEN '已出貨'
        WHEN 'DELIVERED' THEN '已送達'
        WHEN 'COMPLETED' THEN '已完成'
        WHEN 'CANCELLED' THEN '已取消'
        ELSE '未知狀態'
    END as order_status_text,

    EXTRACT(DAY FROM (CURRENT_DATE - o.order_date)) as days_since_order,

    -- 商業邏輯欄位
    CASE WHEN o.total_amount >= 1000 THEN true ELSE false END as is_high_value_order,

    CASE
        WHEN u.balance >= 5000 THEN 'VIP'
        WHEN u.balance >= 1000 THEN 'GOLD'
        WHEN u.balance >= 100 THEN 'SILVER'
        ELSE 'BRONZE'
    END as customer_level,

    CASE
        WHEN o.status IN ('DELIVERED', 'COMPLETED') THEN '已完成'
        WHEN o.status = 'SHIPPED' THEN '運送中'
        WHEN o.status IN ('PENDING', 'CONFIRMED') THEN '處理中'
        ELSE '異常'
    END as fulfillment_status

FROM orders o
INNER JOIN users u ON o.user_id = u.id
INNER JOIN order_items oi ON o.id = oi.order_id
INNER JOIN products p ON oi.product_id = p.id
WHERE 1=1
    -- 訂單條件
    [AND o.status = :orderStatus]
    [AND o.order_date >= :startDate]
    [AND o.order_date <= :endDate]
    [AND o.total_amount >= :minAmount]
    [AND o.total_amount <= :maxAmount]
    [AND o.payment_method = :paymentMethod]

    -- 用戶條件
    [AND u.username = :username]
    [AND u.email = :userEmail]
    [AND u.is_active = :userActive]

    -- 商品條件
    [AND p.category = :productCategory]
    [AND p.name LIKE :productName]
    [AND p.manufacturer = :manufacturer]
    [AND p.price >= :minPrice]
    [AND p.price <= :maxPrice]

ORDER BY o.order_date DESC, o.id DESC
LIMIT 100
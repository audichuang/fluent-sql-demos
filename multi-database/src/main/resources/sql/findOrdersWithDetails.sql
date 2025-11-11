SELECT
    o.id,
    o.order_number,
    o.user_id,
    u.username,
    u.email,
    o.product_id,
    p.product_name,
    p.product_code,
    o.quantity,
    o.unit_price,
    o.total_amount,
    o.discount_amount,
    o.status,
    o.payment_method,
    o.shipping_address,
    o.order_date,
    o.shipped_date,
    o.delivered_date,
    o.notes
FROM orders o
INNER JOIN users u ON o.user_id = u.id
INNER JOIN products p ON o.product_id = p.id
WHERE 1=1
[AND o.status = :status]
[AND o.user_id = :userId]
[AND o.product_id = :productId]
[AND o.order_date >= :startDate]
[AND o.order_date <= :endDate]
[AND u.username = :username]
[AND p.category = :productCategory]
[AND o.total_amount >= :minAmount]
[AND o.total_amount <= :maxAmount]
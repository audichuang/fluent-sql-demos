SELECT
    COUNT(*) as total_orders,
    SUM(total_amount) as total_revenue,
    AVG(total_amount) as average_order_value,
    MAX(total_amount) as max_order_value,
    MIN(total_amount) as min_order_value,
    COUNT(DISTINCT user_id) as unique_customers,
    COUNT(DISTINCT product_id) as unique_products
FROM orders o
WHERE 1=1
[AND o.status = :status]
[AND o.order_date >= :startDate]
[AND o.order_date <= :endDate]
[AND o.user_id = :userId]
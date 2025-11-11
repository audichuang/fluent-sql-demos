SELECT
    order_id,
    user_id,
    product_id,
    quantity,
    total_amount,
    order_status,
    created_at
FROM orders
ORDER BY order_id DESC

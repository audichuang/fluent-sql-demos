SELECT
    order_id,
    user_id,
    product_id,
    quantity,
    total_amount,
    order_status,
    created_at
FROM orders
WHERE order_id = :orderId

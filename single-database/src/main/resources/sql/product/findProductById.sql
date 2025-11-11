SELECT
    product_id,
    product_name,
    price,
    stock_quantity,
    created_at
FROM products
WHERE product_id = :productId

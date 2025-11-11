UPDATE products
SET stock_quantity = stock_quantity - :quantity
WHERE product_id = :productId
  AND stock_quantity >= :quantity

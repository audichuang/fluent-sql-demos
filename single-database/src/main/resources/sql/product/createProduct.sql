INSERT INTO products (product_name, price, stock_quantity)
VALUES (:productName, :price, COALESCE(:stockQuantity, 0))

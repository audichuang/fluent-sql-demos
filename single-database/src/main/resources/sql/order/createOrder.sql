INSERT INTO orders (user_id, product_id, quantity, total_amount, order_status)
VALUES (:userId, :productId, :quantity, :totalAmount, 'COMPLETED')

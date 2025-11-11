SELECT
    id,
    product_code,
    product_name,
    category,
    price,
    cost,
    stock_quantity,
    min_stock,
    is_available,
    weight,
    created_at,
    updated_at,
    description,
    manufacturer
FROM products
WHERE 1=1
[AND is_available = :isAvailable]
[AND category = :category]
[AND price >= :minPrice]
[AND price <= :maxPrice]
[AND stock_quantity >= :minStock]
[AND product_name LIKE :productNameLike]
[AND manufacturer = :manufacturer]
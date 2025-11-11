package io.github.fluentsql.demo.singledb.repository;

import io.github.audichuang.fluentsql.FluentSql;
import io.github.fluentsql.demo.singledb.domain.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductRepository {

    private final FluentSql fluentSql;

    public List<Product> findAll() {
        return fluentSql
                .sqlFile("product/findAllProducts")
                .as(Product.class)
                .getList();
    }

    public Optional<Product> findById(Long productId) {
        return fluentSql
                .sqlFile("product/findProductById")
                .param("productId", productId)
                .as(Product.class)
                .getOne();
    }

    public void create(String productName, BigDecimal price, Integer stockQuantity) {
        fluentSql
                .sqlFile("product/createProduct")
                .param("productName", productName)
                .param("price", price)
                .param("stockQuantity", stockQuantity)
                .execute();
    }

    public int reduceStock(Long productId, Integer quantity) {
        return fluentSql
                .sqlFile("product/reduceStock")
                .param("productId", productId)
                .param("quantity", quantity)
                .execute();
    }
}

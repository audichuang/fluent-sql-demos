package io.github.fluentsql.demo.singledb.service;

import io.github.fluentsql.demo.singledb.domain.Product;
import io.github.fluentsql.demo.singledb.dto.CreateProductRequest;
import io.github.fluentsql.demo.singledb.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<Product> findAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product findProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
    }

    @Transactional
    public void createProduct(CreateProductRequest request) {
        productRepository.create(
                request.getProductName(),
                request.getPrice(),
                request.getStockQuantity()
        );
    }
}

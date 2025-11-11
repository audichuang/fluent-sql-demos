package io.github.fluentsql.demo.singledb.controller;

import io.github.fluentsql.demo.singledb.domain.Product;
import io.github.fluentsql.demo.singledb.dto.ApiResponse;
import io.github.fluentsql.demo.singledb.dto.CreateProductRequest;
import io.github.fluentsql.demo.singledb.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ApiResponse<List<Product>> getAllProducts() {
        List<Product> products = productService.findAllProducts();
        return ApiResponse.success(products);
    }

    @GetMapping("/{productId}")
    public ApiResponse<Product> getProductById(@PathVariable Long productId) {
        Product product = productService.findProductById(productId);
        return ApiResponse.success(product);
    }

    @PostMapping
    public ApiResponse<String> createProduct(@Valid @RequestBody CreateProductRequest request) {
        productService.createProduct(request);
        return ApiResponse.success("Product created successfully");
    }
}

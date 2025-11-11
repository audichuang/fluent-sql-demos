package io.github.fluentsql.demo.singledb.service;

import io.github.fluentsql.demo.singledb.domain.Order;
import io.github.fluentsql.demo.singledb.domain.Product;
import io.github.fluentsql.demo.singledb.dto.CreateOrderRequest;
import io.github.fluentsql.demo.singledb.repository.OrderRepository;
import io.github.fluentsql.demo.singledb.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<Order> findAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Order findOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }

    /**
     * Create order with transaction management.
     * This method demonstrates:
     * 1. Reading product information
     * 2. Reducing stock (optimistic locking with WHERE condition)
     * 3. Creating order record
     *
     * If stock is insufficient, the transaction will rollback.
     */
    @Transactional
    public void createOrder(CreateOrderRequest request) {
        // 1. Get product information
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + request.getProductId()));

        // 2. Check stock availability
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new RuntimeException(
                    String.format("Insufficient stock. Available: %d, Requested: %d",
                            product.getStockQuantity(), request.getQuantity())
            );
        }

        // 3. Calculate total amount
        BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        // 4. Reduce stock (atomic operation with WHERE condition)
        int updatedRows = productRepository.reduceStock(request.getProductId(), request.getQuantity());

        if (updatedRows == 0) {
            throw new RuntimeException(
                    "Failed to reduce stock. Product may have been modified or stock is insufficient."
            );
        }

        // 5. Create order
        orderRepository.create(
                request.getUserId(),
                request.getProductId(),
                request.getQuantity(),
                totalAmount
        );
    }
}

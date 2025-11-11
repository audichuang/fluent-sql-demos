package io.github.fluentsql.demo.singledb.controller;

import io.github.fluentsql.demo.singledb.domain.Order;
import io.github.fluentsql.demo.singledb.dto.ApiResponse;
import io.github.fluentsql.demo.singledb.dto.CreateOrderRequest;
import io.github.fluentsql.demo.singledb.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public ApiResponse<List<Order>> getAllOrders() {
        List<Order> orders = orderService.findAllOrders();
        return ApiResponse.success(orders);
    }

    @GetMapping("/{orderId}")
    public ApiResponse<Order> getOrderById(@PathVariable Long orderId) {
        Order order = orderService.findOrderById(orderId);
        return ApiResponse.success(order);
    }

    @PostMapping
    public ApiResponse<String> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        orderService.createOrder(request);
        return ApiResponse.success("Order created successfully");
    }
}

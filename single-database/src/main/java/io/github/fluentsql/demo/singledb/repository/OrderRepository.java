package io.github.fluentsql.demo.singledb.repository;

import io.github.audichuang.fluentsql.FluentSql;
import io.github.fluentsql.demo.singledb.domain.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRepository {

    private final FluentSql fluentSql;

    public List<Order> findAll() {
        return fluentSql
                .sqlFile("order/findAllOrders")
                .as(Order.class)
                .getList();
    }

    public Optional<Order> findById(Long orderId) {
        return fluentSql
                .sqlFile("order/findOrderById")
                .param("orderId", orderId)
                .as(Order.class)
                .getOne();
    }

    public void create(Long userId, Long productId, Integer quantity, BigDecimal totalAmount) {
        fluentSql
                .sqlFile("order/createOrder")
                .param("userId", userId)
                .param("productId", productId)
                .param("quantity", quantity)
                .param("totalAmount", totalAmount)
                .execute();
    }
}

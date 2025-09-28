package com.food.delivery.order.domain.port.out;

import com.food.delivery.order.domain.model.Order;
import com.food.delivery.order.domain.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepositoryPort {
    Order save(Order order);
    Optional<Order> findById(UUID id);
    Page<Order> findByUserId(UUID userId, Pageable pageable);
    Page<Order> findAll(Pageable pageable);
    void update(Order order);
    
    // Scheduler methods
    Page<Order> findByStatusAndCreatedAtBefore(OrderStatus status, OffsetDateTime before, Pageable pageable);
    long countByStatusAndUpdatedAtBefore(OrderStatus status, OffsetDateTime before);
}
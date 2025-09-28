package com.food.delivery.order.adapter.out.persistence;

import com.food.delivery.order.adapter.out.persistence.entity.OrderEntity;
import com.food.delivery.order.domain.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.UUID;

@Repository
public interface SpringDataOrderRepository extends JpaRepository<OrderEntity, UUID> {
    Page<OrderEntity> findByUserId(UUID userId, Pageable pageable);
    Page<OrderEntity> findByStatusAndCreatedAtBefore(OrderStatus status, OffsetDateTime before, Pageable pageable);
    long countByStatusAndUpdatedAtBefore(OrderStatus status, OffsetDateTime before);
}
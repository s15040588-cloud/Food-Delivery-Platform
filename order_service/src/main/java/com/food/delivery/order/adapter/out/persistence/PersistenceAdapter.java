package com.food.delivery.order.adapter.out.persistence;

import com.food.delivery.order.adapter.out.persistence.entity.OrderEntity;
import com.food.delivery.order.adapter.out.persistence.entity.OrderItemEntity;
import com.food.delivery.order.adapter.out.persistence.entity.PaymentEntity;
import com.food.delivery.order.domain.model.Order;
import com.food.delivery.order.domain.model.OrderItem;
import com.food.delivery.order.domain.model.Payment;
import com.food.delivery.order.domain.model.enums.OrderStatus;
import com.food.delivery.order.domain.port.out.OrderRepositoryPort;
import com.food.delivery.order.domain.port.out.PaymentRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class PersistenceAdapter implements OrderRepositoryPort, PaymentRepositoryPort {

    private final SpringDataOrderRepository orderRepository;
    private final SpringDataPaymentRepository paymentRepository;

    @Override
    public Order save(Order order) {
        log.debug("Saving order: {}", order.getId());
        OrderEntity entity = toEntity(order);
        OrderEntity savedEntity = orderRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Order> findById(UUID id) {
        log.debug("Finding order by id: {}", id);
        return orderRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Page<Order> findByUserId(UUID userId, Pageable pageable) {
        log.debug("Finding orders by user id: {}", userId);
        return orderRepository.findByUserId(userId, pageable).map(this::toDomain);
    }

    @Override
    public Page<Order> findAll(Pageable pageable) {
        log.debug("Finding all orders");
        return orderRepository.findAll(pageable).map(this::toDomain);
    }

    @Override
    public void update(Order order) {
        log.debug("Updating order: {}", order.getId());
        orderRepository.findById(order.getId()).ifPresent(entity -> {
            entity.setStatus(order.getStatus());
            entity.setUpdatedAt(order.getUpdatedAt());
            entity.setConfirmedAt(order.getConfirmedAt());
            entity.setOutForDeliveryAt(order.getOutForDeliveryAt());
            entity.setCompletedAt(order.getCompletedAt());
            orderRepository.save(entity);
        });
    }

    @Override
    public Page<Order> findByStatusAndCreatedAtBefore(OrderStatus status, OffsetDateTime before, Pageable pageable) {
        log.debug("Finding orders by status {} and created before {}", status, before);
        return orderRepository.findByStatusAndCreatedAtBefore(status, before, pageable).map(this::toDomain);
    }

    @Override
    public long countByStatusAndUpdatedAtBefore(OrderStatus status, OffsetDateTime before) {
        log.debug("Counting orders by status {} and updated before {}", status, before);
        return orderRepository.countByStatusAndUpdatedAtBefore(status, before);
    }

    @Override
    public Payment save(Payment payment) {
        log.debug("Saving payment: {}", payment.getId());
        PaymentEntity entity = new PaymentEntity();
        entity.setId(payment.getId());
        entity.setOrderId(payment.getOrderId());
        entity.setMethod(payment.getMethod());
        entity.setStatus(payment.getStatus());
        entity.setCreatedAt(payment.getCreatedAt());
        PaymentEntity savedEntity = paymentRepository.save(entity);
        return payment;
    }

    private Order toDomain(OrderEntity entity) {
        List<OrderItem> items = entity.getItems().stream()
                .map(item -> new OrderItem(
                        item.getId(),
                        item.getDishId(),
                        item.getDishName(),
                        item.getPrice(),
                        item.getQuantity()
                ))
                .collect(Collectors.toList());

        return new Order(
                entity.getId(),
                entity.getUserId(),
                entity.getRestaurantId(),
                items,
                entity.getTotal(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getStatus(),
                entity.getConfirmedAt(),
                entity.getOutForDeliveryAt(),
                entity.getCompletedAt()
        );
    }

    private OrderEntity toEntity(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.setId(order.getId());
        entity.setUserId(order.getUserId());
        entity.setRestaurantId(order.getRestaurantId());
        entity.setStatus(order.getStatus());
        entity.setTotal(order.getTotal());
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());
        entity.setConfirmedAt(order.getConfirmedAt());
        entity.setOutForDeliveryAt(order.getOutForDeliveryAt());
        entity.setCompletedAt(order.getCompletedAt());

        List<OrderItemEntity> itemEntities = order.getItems().stream()
                .map(item -> {
                    OrderItemEntity itemEntity = new OrderItemEntity();
                    itemEntity.setId(item.getId());
                    itemEntity.setOrder(entity);
                    itemEntity.setDishId(item.getDishId());
                    itemEntity.setDishName(item.getDishName());
                    itemEntity.setPrice(item.getPrice());
                    itemEntity.setQuantity(item.getQuantity());
                    return itemEntity;
                })
                .collect(Collectors.toList());

        entity.setItems(itemEntities);
        return entity;
    }
}
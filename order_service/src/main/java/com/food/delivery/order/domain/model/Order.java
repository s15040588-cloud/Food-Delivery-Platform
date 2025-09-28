package com.food.delivery.order.domain.model;

import com.food.delivery.order.domain.model.enums.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class Order {
    private final UUID id;
    private final UUID userId;
    private final UUID restaurantId;
    private final List<OrderItem> items;
    private final BigDecimal total;
    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OrderStatus status;
    private OffsetDateTime confirmedAt;
    private OffsetDateTime outForDeliveryAt;
    private OffsetDateTime completedAt;

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setConfirmedAt(OffsetDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    public void setOutForDeliveryAt(OffsetDateTime outForDeliveryAt) {
        this.outForDeliveryAt = outForDeliveryAt;
    }

    public void setCompletedAt(OffsetDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getRestaurantId() {
        return restaurantId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public OffsetDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public OffsetDateTime getOutForDeliveryAt() {
        return outForDeliveryAt;
    }

    public OffsetDateTime getCompletedAt() {
        return completedAt;
    }

    public Order(UUID id, UUID userId, UUID restaurantId,
                 List<OrderItem> items, BigDecimal total, OffsetDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.restaurantId = restaurantId;
        this.items = items;
        this.total = total;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
        this.status = OrderStatus.PLACED;
    }



    public Order(UUID id, UUID userId, UUID restaurantId,
                 List<OrderItem> items, BigDecimal total, OffsetDateTime createdAt,
                 OffsetDateTime updatedAt, OrderStatus status, OffsetDateTime confirmedAt,
                 OffsetDateTime outForDeliveryAt, OffsetDateTime completedAt) {
        this.id = id;
        this.userId = userId;
        this.restaurantId = restaurantId;
        this.items = items;
        this.total = total;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.status = status;
        this.confirmedAt = confirmedAt;
        this.outForDeliveryAt = outForDeliveryAt;
        this.completedAt = completedAt;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
        this.updatedAt = OffsetDateTime.now();

        switch (status) {
            case CONFIRMED:
                this.confirmedAt = OffsetDateTime.now();
                break;
            case OUT_FOR_DELIVERY:
                this.outForDeliveryAt = OffsetDateTime.now();
                break;
            case COMPLETED:
                this.completedAt = OffsetDateTime.now();
                break;
        }
    }
}
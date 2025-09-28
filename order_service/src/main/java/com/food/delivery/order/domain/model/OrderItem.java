package com.food.delivery.order.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class OrderItem {
    private final UUID id;
    private final UUID dishId;
    private final String dishName;
    private final BigDecimal price;
    private final int quantity;



    public OrderItem(UUID id, UUID dishId, String dishName, BigDecimal price, int quantity) {
        this.id = id;
        this.dishId = dishId;
        this.dishName = dishName;
        this.price = price;
        this.quantity = quantity;
    }

    public UUID getId() {
        return id;
    }

    public UUID getDishId() {
        return dishId;
    }

    public String getDishName() {
        return dishName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
}
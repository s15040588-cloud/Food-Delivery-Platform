package com.food.delivery.order.shared.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class OrderRequestDto {
    @NotNull
    private UUID restaurantId;

    @NotBlank
    private String paymentMethod;

    @Size(min = 1)
    @NotNull
    private List<OrderItemDto> items;


    public OrderRequestDto(UUID restaurantId, String paymentMethod, List<OrderItemDto> items) {
        this.restaurantId = restaurantId;
        this.paymentMethod = paymentMethod;
        this.items = items;
    }

    public UUID getRestaurantId() {
        return restaurantId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public List<OrderItemDto> getItems() {
        return items;
    }

    public void setRestaurantId(UUID restaurantId) {
        this.restaurantId = restaurantId;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setItems(List<OrderItemDto> items) {
        this.items = items;
    }
}
package com.food.delivery.order.domain.port.out;

import java.util.UUID;

public interface RestaurantAvailabilityPort {
    boolean isAvailable(UUID restaurantId);
}
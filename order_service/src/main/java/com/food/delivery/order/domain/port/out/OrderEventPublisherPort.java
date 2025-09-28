package com.food.delivery.order.domain.port.out;

import com.food.delivery.order.domain.model.Order;

public interface OrderEventPublisherPort {
    void publishOrderCreated(Order order);
    void publishOrderConfirmed(Order order);
    void publishOrderOutForDelivery(Order order);
    void publishOrderCompleted(Order order);
    void publishOrderReminder(Order order);
    void publishOrderCancelled(Order order);
}
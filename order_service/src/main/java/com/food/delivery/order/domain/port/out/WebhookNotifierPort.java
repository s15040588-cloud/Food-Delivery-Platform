package com.food.delivery.order.domain.port.out;

import com.food.delivery.order.domain.model.Order;

public interface WebhookNotifierPort {
    void notifyOrderStatusChange(Order order, String eventType);
}
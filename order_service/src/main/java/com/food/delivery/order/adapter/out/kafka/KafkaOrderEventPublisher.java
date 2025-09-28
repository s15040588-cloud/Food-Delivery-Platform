package com.food.delivery.order.adapter.out.kafka;

import com.food.delivery.order.adapter.out.kafka.event.OrderEvent;
import com.food.delivery.order.domain.model.Order;
import com.food.delivery.order.domain.model.OrderItem;
import com.food.delivery.order.domain.port.out.OrderEventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaOrderEventPublisher implements OrderEventPublisherPort {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Value("${app.kafka.topics.orders:orders}")
    private String topic;
    private OrderEvent createOrderEvent(String eventType, Order order) {
        List<OrderEvent.OrderItemEvent> itemEvents = order.getItems().stream()
                .map(item -> new OrderEvent.OrderItemEvent(
                        item.getId(),
                        item.getDishId(),
                        item.getDishName(),
                        item.getPrice(),
                        item.getQuantity()
                ))
                .toList();
        
        return new OrderEvent(
                eventType,
                order.getId(),
                order.getUserId(),
                order.getRestaurantId(),
                order.getStatus().toString(),
                order.getTotal(),
                order.getUpdatedAt(),
                itemEvents
        );
    }

    @Override
    public void publishOrderCreated(Order order) {
        OrderEvent event = createOrderEvent("OrderCreated", order);
        kafkaTemplate.send(topic, order.getId().toString(), event);
        log.info("Published OrderCreated for order {}", order.getId());
    }

    @Override
    public void publishOrderConfirmed(Order order) {
        OrderEvent event = createOrderEvent("OrderConfirmed", order);
        kafkaTemplate.send(topic, order.getId().toString(), event);
        log.info("Published OrderConfirmed for order {}", order.getId());
    }

    @Override
    public void publishOrderOutForDelivery(Order order) {
        OrderEvent event = createOrderEvent("OrderOutForDelivery", order);
        kafkaTemplate.send(topic, order.getId().toString(), event);
        log.info("Published OrderOutForDelivery for order {}", order.getId());
    }

    @Override
    public void publishOrderCompleted(Order order) {
        OrderEvent event = createOrderEvent("OrderCompleted", order);
        kafkaTemplate.send(topic, order.getId().toString(), event);
        log.info("Published OrderCompleted for order {}", order.getId());
    }

    @Override
    public void publishOrderReminder(Order order) {
        OrderEvent event = createOrderEvent("OrderReminder", order);
        kafkaTemplate.send(topic, order.getId().toString(), event);
        log.info("Published OrderReminder for order {}", order.getId());
    }

    @Override
    public void publishOrderCancelled(Order order) {
        OrderEvent event = createOrderEvent("OrderCancelled", order);
        kafkaTemplate.send(topic, order.getId().toString(), event);
        log.info("Published OrderCancelled for order {}", order.getId());
    }
}
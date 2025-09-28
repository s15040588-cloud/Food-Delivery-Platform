package com.food.delivery.order.adapter.out.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {
    private String eventType;
    private UUID orderId;
    private UUID userId;
    private UUID restaurantId;
    private String status;
    private BigDecimal total;
    private OffsetDateTime timestamp;
    private List<OrderItemEvent> items;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemEvent {
        private UUID id;
        private UUID dishId;
        private String dishName;
        private BigDecimal price;
        private Integer quantity;
    }
}
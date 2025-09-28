package com.food.delivery.order.shared.mapper;

import com.food.delivery.order.domain.model.Order;
import com.food.delivery.order.domain.model.OrderItem;
import com.food.delivery.order.shared.dto.OrderItemDto;
import com.food.delivery.order.shared.dto.OrderResponseDto;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Простейший маппер доменных объектов в DTO.
 * (Здесь MapStruct не обязателен; сделали вручную)
 */
@Component
public class OrderMapper {

    /**
     * Конвертация Order -> OrderResponseDto.
     */
    public OrderResponseDto toOrderResponse(Order order) {
        return new OrderResponseDto(
                order.getId(),
                order.getUserId(),
                order.getRestaurantId(),
                order.getStatus().name(),
                order.getTotal(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getConfirmedAt(),
                order.getOutForDeliveryAt(),
                order.getCompletedAt(),
                order.getItems().stream().map(this::mapItem).collect(Collectors.toList())
        );
    }

    // Конвертируем OrderItem -> OrderItemDto
    private OrderItemDto mapItem(OrderItem it) {
        return new OrderItemDto(it.getDishId(), it.getDishName(), it.getPrice(), it.getQuantity());
    }
}

package com.food.delivery.order.shared.mapper;

import com.food.delivery.order.domain.model.Order;
import com.food.delivery.order.domain.model.OrderItem;
import com.food.delivery.order.shared.dto.OrderItemDto;
import com.food.delivery.order.shared.dto.OrderResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapp {
    OrderMapper INSTANCE = Mappers.getMapper(OrderMapper.class);

    @Mapping(source = "status", target = "status")
    OrderResponseDto toOrderResponse(Order order);

    List<OrderItemDto> mapItems(List<OrderItem> items);

    @Mapping(source = "dishId", target = "dishId")
    @Mapping(source = "dishName", target = "name")
    OrderItemDto toOrderItemDto(OrderItem item);
}
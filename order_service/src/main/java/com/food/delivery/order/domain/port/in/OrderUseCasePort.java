package com.food.delivery.order.domain.port.in;

import com.food.delivery.order.shared.dto.OrderRequestDto;
import com.food.delivery.order.shared.dto.OrderResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderUseCasePort {
    OrderResponseDto placeOrder(UUID userId, OrderRequestDto request);
    Page<OrderResponseDto> listOrders(UUID userId, boolean isAdmin, Pageable pageable);
    OrderResponseDto getOrder(UUID userId, UUID orderId, boolean isAdmin);
    OrderResponseDto updateStatus(UUID userId, UUID orderId, String status);
    byte[] generateReceipt(UUID userId, UUID orderId, boolean isAdmin);
}
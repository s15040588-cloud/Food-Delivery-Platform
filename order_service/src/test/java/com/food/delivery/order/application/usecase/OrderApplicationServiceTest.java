package com.food.delivery.order.application.usecase;

import com.food.delivery.order.adapter.out.pdf.PdfReceiptGenerator;
import com.food.delivery.order.domain.model.Order;
import com.food.delivery.order.domain.model.OrderItem;
import com.food.delivery.order.domain.model.Payment;
import com.food.delivery.order.domain.model.enums.OrderStatus;
import com.food.delivery.order.domain.port.out.*;
import com.food.delivery.order.shared.dto.OrderItemDto;
import com.food.delivery.order.shared.dto.OrderRequestDto;
import com.food.delivery.order.shared.dto.OrderResponseDto;
import com.food.delivery.order.shared.mapper.OrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderApplicationServiceTest {

    @Mock
    private OrderRepositoryPort orderRepository;
    
    @Mock
    private PaymentRepositoryPort paymentRepository;
    
    @Mock
    private RestaurantAvailabilityPort restaurantAvailability;
    
    @Mock
    private OrderEventPublisherPort eventPublisher;
    
    @Mock
    private WebhookNotifierPort webhookNotifier;
    
    @Mock
    private OrderMapper mapper;
    
    @Mock
    private PdfReceiptGenerator pdfGenerator;

    private OrderApplicationService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderApplicationService(
                orderRepository,
                paymentRepository,
                restaurantAvailability,
                eventPublisher,
                webhookNotifier,
                mapper,
                pdfGenerator
        );
    }

    @Test
    void placeOrder_ShouldCreateOrderSuccessfully_WhenRestaurantIsAvailable() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID restaurantId = UUID.randomUUID();
        
        OrderItemDto itemDto = new OrderItemDto(
                UUID.randomUUID(),
                "Pizza Margherita",
                new BigDecimal("18.99"),
                2
        );
        
        OrderRequestDto request = new OrderRequestDto(
                restaurantId,
                "CREDIT_CARD",
                List.of(itemDto)

        );
        
        Order expectedOrder = createTestOrder(userId, restaurantId);
        OrderResponseDto expectedResponse = new OrderResponseDto();
        
        when(restaurantAvailability.isAvailable(restaurantId)).thenReturn(true);
        when(orderRepository.save(any(Order.class))).thenReturn(expectedOrder);
        when(paymentRepository.save(any(Payment.class))).thenReturn(mock(Payment.class));
        when(mapper.toOrderResponse(any(Order.class))).thenReturn(expectedResponse);

        // When
        OrderResponseDto result = orderService.placeOrder(userId, request);

        // Then
        assertNotNull(result);
        verify(orderRepository).save(any(Order.class));
        verify(paymentRepository).save(any(Payment.class));
        verify(eventPublisher).publishOrderCreated(any(Order.class));
        verify(webhookNotifier).notifyOrderStatusChange(any(Order.class), eq("OrderCreated"));
    }

    @Test
    void placeOrder_ShouldThrowException_WhenRestaurantIsNotAvailable() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID restaurantId = UUID.randomUUID();
        OrderItemDto itemDto = new OrderItemDto(
                UUID.randomUUID(),
                "Pizza Margherita",
                new BigDecimal("18.99"),
                2
        );
        
        OrderRequestDto request = new OrderRequestDto(
                restaurantId,
                "CREDIT_CARD",
                List.of(itemDto)
        );
        
        when(restaurantAvailability.isAvailable(restaurantId)).thenReturn(false);

        // When & Then
        assertThrows(IllegalStateException.class, 
                () -> orderService.placeOrder(userId, request));
        
        verify(orderRepository, never()).save(any());
        verify(eventPublisher, never()).publishOrderCreated(any());
    }

    @Test
    void updateStatus_ShouldUpdateOrderAndPublishEvent() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        Order order = createTestOrder(userId, UUID.randomUUID());
        OrderResponseDto expectedResponse = new OrderResponseDto();
        
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(mapper.toOrderResponse(any(Order.class))).thenReturn(expectedResponse);

        // When
        OrderResponseDto result = orderService.updateStatus(userId, orderId, "CONFIRMED");

        // Then
        assertNotNull(result);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        verify(orderRepository).update(order);
        verify(eventPublisher).publishOrderConfirmed(order);
        verify(webhookNotifier).notifyOrderStatusChange(order, "OrderConfirmed");
    }

    @Test
    void generateReceipt_ShouldReturnPdfBytes_WhenOrderExists() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        Order order = createTestOrder(userId, UUID.randomUUID());
        byte[] expectedPdf = "PDF content".getBytes();
        
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(pdfGenerator.generateReceipt(order)).thenReturn(expectedPdf);

        // When
        byte[] result = orderService.generateReceipt(userId, orderId, false);

        // Then
        assertNotNull(result);
        assertArrayEquals(expectedPdf, result);
        verify(pdfGenerator).generateReceipt(order);
    }

    @Test
    void generateReceipt_ShouldThrowSecurityException_WhenUserDoesNotOwnOrder() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID differentUserId = UUID.randomUUID();
        Order order = createTestOrder(differentUserId, UUID.randomUUID());
        
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        // When & Then
        assertThrows(SecurityException.class, 
                () -> orderService.generateReceipt(userId, orderId, false));
        
        verify(pdfGenerator, never()).generateReceipt(any());
    }

    private Order createTestOrder(UUID userId, UUID restaurantId) {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Pizza Margherita",
                new BigDecimal("18.99"),
                2
        );
        
        return new Order(
                UUID.randomUUID(),
                userId,
                restaurantId,
                List.of(item),
                new BigDecimal("37.98"),
                OffsetDateTime.now()
        );
    }
}
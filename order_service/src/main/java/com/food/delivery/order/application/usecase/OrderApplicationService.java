package com.food.delivery.order.application.usecase;

import com.food.delivery.order.adapter.out.kafka.KafkaOrderEventPublisher;
import com.food.delivery.order.adapter.out.persistence.PersistenceAdapter;
import com.food.delivery.order.adapter.out.restaurant.HttpRestaurantAvailabilityAdapter;
import com.food.delivery.order.adapter.out.webhook.WebhookNotifierAdapter;
import com.food.delivery.order.domain.model.Order;
import com.food.delivery.order.domain.model.OrderItem;
import com.food.delivery.order.domain.model.Payment;
import com.food.delivery.order.domain.model.enums.OrderStatus;
import com.food.delivery.order.domain.port.in.OrderUseCasePort;
import com.food.delivery.order.domain.port.out.*;
import com.food.delivery.order.domain.service.DomainValidators;
import com.food.delivery.order.shared.dto.OrderRequestDto;
import com.food.delivery.order.shared.dto.OrderResponseDto;
import com.food.delivery.order.shared.mapper.OrderMapper;
import com.food.delivery.order.adapter.out.pdf.PdfReceiptGenerator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderApplicationService implements OrderUseCasePort {
    private static final Logger log = LoggerFactory.getLogger(OrderApplicationService.class);

    private final OrderRepositoryPort orderRepository;
    private final PaymentRepositoryPort paymentRepository;
    private final RestaurantAvailabilityPort restaurantAvailability;
    private final OrderEventPublisherPort eventPublisher;
    private final WebhookNotifierPort webhookNotifier;
    private final OrderMapper mapper;
    private final PdfReceiptGenerator pdfGenerator;

    @Override
    @Transactional
    public OrderResponseDto placeOrder(UUID userId, OrderRequestDto request) {
        if (!restaurantAvailability.isAvailable(request.getRestaurantId())) {
            throw new IllegalStateException("Restaurant is not available");
        }

        List<OrderItem> items = request.getItems().stream()
                .map(item -> new OrderItem(
                        UUID.randomUUID(),
                        item.getDishId(),
                        item.getName(),
                        item.getPrice(),
                        item.getQuantity()
                ))
                .collect(Collectors.toList());

        BigDecimal total = items.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        DomainValidators.validateAmount(total);

        Order order = new Order(
                UUID.randomUUID(),
                userId,
                request.getRestaurantId(),
                items,
                total,
                OffsetDateTime.now()
        );

        orderRepository.save(order);

        Payment payment = new Payment(
                UUID.randomUUID(),
                order.getId(),
                request.getPaymentMethod(),
                "PAID",
                OffsetDateTime.now()
        );
        paymentRepository.save(payment);

        eventPublisher.publishOrderCreated(order);
        webhookNotifier.notifyOrderStatusChange(order, "OrderCreated");

        log.info("Order created successfully: {}", order.getId());
        return mapper.toOrderResponse(order);
    }

    @Override
    public Page<OrderResponseDto> listOrders(UUID userId, boolean isAdmin, Pageable pageable) {
        Page<Order> orders = isAdmin ?
                orderRepository.findAll(pageable) :
                orderRepository.findByUserId(userId, pageable);
        return orders.map(mapper::toOrderResponse);
    }

    @Override
    public OrderResponseDto getOrder(UUID userId, UUID orderId, boolean isAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Order not found"));

        if (!isAdmin && !order.getUserId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        return mapper.toOrderResponse(order);
    }

    @Override
    @Transactional
    public OrderResponseDto updateStatus(UUID userId, UUID orderId, String statusStr) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Order not found"));

        OrderStatus status = OrderStatus.valueOf(statusStr);
        order.setStatus(status);
        orderRepository.update(order);

        switch (status) {
            case CONFIRMED:
                eventPublisher.publishOrderConfirmed(order);
                webhookNotifier.notifyOrderStatusChange(order, "OrderConfirmed");
                break;
            case OUT_FOR_DELIVERY:
                eventPublisher.publishOrderOutForDelivery(order);
                webhookNotifier.notifyOrderStatusChange(order, "OrderOutForDelivery");
                break;
            case COMPLETED:
                eventPublisher.publishOrderCompleted(order);
                webhookNotifier.notifyOrderStatusChange(order, "OrderCompleted");
                break;
        }

        log.info("Order status updated to {} for order {}", status, orderId);
        return mapper.toOrderResponse(order);
    }

    @Override
    public byte[] generateReceipt(UUID userId, UUID orderId, boolean isAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Order not found"));

        if (!isAdmin && !order.getUserId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        return pdfGenerator.generateReceipt(order);
    }
}
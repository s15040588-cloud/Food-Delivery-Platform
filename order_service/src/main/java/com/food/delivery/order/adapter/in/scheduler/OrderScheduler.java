package com.food.delivery.order.adapter.in.scheduler;

import com.food.delivery.order.domain.model.Order;
import com.food.delivery.order.domain.model.enums.OrderStatus;
import com.food.delivery.order.domain.port.out.OrderEventPublisherPort;
import com.food.delivery.order.domain.port.out.OrderRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderScheduler {

    private final OrderRepositoryPort orderRepository;
    private final OrderEventPublisherPort eventPublisher;

    @Value("${app.order.reminder.minutes:30}")
    private int reminderMinutes;

    @Value("${app.order.auto-cancel.minutes:60}")
    private int autoCancelMinutes;

    /**
     * Runs every 5 minutes to check for orders that need reminders or auto-cancellation
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    @Transactional
    public void processStaleOrders() {
        log.debug("Starting stale orders processing");
        
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime reminderThreshold = now.minusMinutes(reminderMinutes);
        OffsetDateTime cancelThreshold = now.minusMinutes(autoCancelMinutes);

        // Find PLACED orders that are older than threshold
        Page<Order> stalePlacedOrders = orderRepository.findByStatusAndCreatedAtBefore(
                OrderStatus.PLACED, 
                cancelThreshold,
                PageRequest.of(0, 100)
        );

        // Auto-cancel very old PLACED orders
        for (Order order : stalePlacedOrders.getContent()) {
            if (order.getCreatedAt().isBefore(cancelThreshold)) {
                log.info("Auto-canceling order {} - placed at {} (older than {} minutes)", 
                        order.getId(), order.getCreatedAt(), autoCancelMinutes);
                
                order.setStatus(OrderStatus.CANCELLED);
                orderRepository.update(order);
                eventPublisher.publishOrderCancelled(order);
            } else if (order.getCreatedAt().isBefore(reminderThreshold)) {
                log.info("Sending reminder for order {} - placed at {} (older than {} minutes)", 
                        order.getId(), order.getCreatedAt(), reminderMinutes);
                
                eventPublisher.publishOrderReminder(order);
            }
        }

        log.debug("Completed stale orders processing. Processed {} orders", 
                stalePlacedOrders.getNumberOfElements());
    }

    /**
     * Daily cleanup of old completed/cancelled orders (optional)
     */
    @Scheduled(cron = "0 2 * * * *") // Daily at 2 AM
    @Transactional(readOnly = true)
    public void cleanupOldOrders() {
        log.info("Starting daily order cleanup");
        
        OffsetDateTime cleanupThreshold = OffsetDateTime.now().minusDays(30);
        
        // Count old completed/cancelled orders for logging
        long completedCount = orderRepository.countByStatusAndUpdatedAtBefore(
                OrderStatus.COMPLETED, cleanupThreshold);
        long cancelledCount = orderRepository.countByStatusAndUpdatedAtBefore(
                OrderStatus.CANCELLED, cleanupThreshold);
        
        log.info("Found {} completed and {} cancelled orders older than 30 days", 
                completedCount, cancelledCount);
        
        // In a real implementation, you might archive these orders instead of deleting
        // For now, just log the counts
    }
}
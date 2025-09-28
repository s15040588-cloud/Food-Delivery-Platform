package com.food.delivery.order.config;

import com.food.delivery.order.adapter.out.persistence.PersistenceAdapter;
import com.food.delivery.order.adapter.out.persistence.SpringDataPaymentRepository;
import com.food.delivery.order.application.usecase.OrderApplicationService;
import com.food.delivery.order.domain.port.out.OrderRepositoryPort;
import com.food.delivery.order.domain.port.out.PaymentRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;


@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class SchedulerConfig {
    private final PersistenceAdapter orderRepository ;
    private final OrderApplicationService orderService;

    private static final Logger log = LoggerFactory.getLogger(OrderApplicationService.class);

    // Ручная инициализация: если свойство app.reminder.minutes отсутствует,
    // будет использовано значение 30. Это и есть единственное изменение.
    @Value("${app.reminder.minutes:30}")
    private int reminderMinutes = 30;

    @Scheduled(fixedRate = 15, timeUnit = TimeUnit.MINUTES)
    public void checkForOrderReminders() {
        OffsetDateTime threshold = OffsetDateTime.now().minusMinutes(reminderMinutes);

        orderRepository.findAll(Pageable.unpaged())
                .getContent()
                .stream()
                .filter(order -> order.getStatus().name().equals("PLACED"))
                .filter(order -> order.getCreatedAt().isBefore(threshold))
                .forEach(order -> {
                    log.info("Sending reminder for order {}", order.getId());
                    orderService.updateStatus(
                            order.getUserId(),
                            order.getId(),
                            "REMINDER_SENT"
                    );
                });

    }
}

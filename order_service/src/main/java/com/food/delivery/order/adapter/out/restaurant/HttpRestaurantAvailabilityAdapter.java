package com.food.delivery.order.adapter.out.restaurant;

import com.food.delivery.order.application.usecase.OrderApplicationService;
import com.food.delivery.order.config.WebClientConfig;
import com.food.delivery.order.domain.port.out.RestaurantAvailabilityPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class HttpRestaurantAvailabilityAdapter implements RestaurantAvailabilityPort {
    private static final Logger log = LoggerFactory.getLogger(OrderApplicationService.class);
    private final WebClient webClient = (WebClient) new WebClientConfig();

    @Value("${app.restaurant.url}")
    private String baseUrl;

    @Override
    public boolean isAvailable(UUID restaurantId) {
        try {
            String url = String.format("%s/restaurants/%s/available", baseUrl, restaurantId);
            Boolean result = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();

            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.warn("Restaurant availability check failed for {} - assuming unavailable", restaurantId, e);
            return false;
        }
    }
}
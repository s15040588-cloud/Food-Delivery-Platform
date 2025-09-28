package com.food.delivery.order.adapter.out.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.delivery.order.application.usecase.OrderApplicationService;
import com.food.delivery.order.config.WebClientConfig;
import com.food.delivery.order.domain.model.Order;
import com.food.delivery.order.domain.port.out.WebhookNotifierPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookNotifierAdapter implements WebhookNotifierPort {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${app.webhook.url:}")
    private String webhookUrl;

    @Value("${app.webhook.secret:}")
    private String secret;

    @Override
    public void notifyOrderStatusChange(Order order, String eventType) {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            log.debug("Webhook URL not configured, skipping notification");
            return;
        }

        if (secret == null || secret.isBlank()) {
            log.warn("Webhook secret not configured, skipping notification for security");
            return;
        }

        sendWebhookWithRetry(order, eventType, 3);
    }
    
    private void sendWebhookWithRetry(Order order, String eventType, int maxRetries) {
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                Map<String, Object> payload = Map.of(
                        "orderId", order.getId(),
                        "userId", order.getUserId(),
                        "restaurantId", order.getRestaurantId(),
                        "status", order.getStatus().name(),
                        "event", eventType,
                        "total", order.getTotal(),
                        "timestamp", order.getUpdatedAt().toString()
                );

                String body = objectMapper.writeValueAsString(payload);
                String signature = "sha256=" + calculateHmacSha256(body, secret);

                webClient.post()
                        .uri(webhookUrl)
                        .header("X-Signature-256", signature)
                        .header("X-Event-Type", eventType)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(body)
                        .retrieve()
                        .toBodilessEntity()
                        .block();

                log.info("Webhook notification sent for order {} on attempt {}", order.getId(), attempt);
                return; // Success, exit retry loop
                
            } catch (Exception e) {
                log.warn("Failed to send webhook for order {} on attempt {}: {}", 
                        order.getId(), attempt, e.getMessage());
                
                if (attempt == maxRetries) {
                    log.error("All webhook attempts failed for order {}", order.getId(), e);
                } else {
                    // Exponential backoff
                    try {
                        Thread.sleep(1000L * attempt);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }
    }

    private String calculateHmacSha256(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKey);

        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder result = new StringBuilder();
        for (byte b : hash) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}
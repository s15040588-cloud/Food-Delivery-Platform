package com.food.delivery.order.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.delivery.order.shared.dto.OrderItemDto;
import com.food.delivery.order.shared.dto.OrderRequestDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebMvc
@Testcontainers
@ActiveProfiles("integration")
@DirtiesContext
@EmbeddedKafka(partitions = 1, topics = {"orders"})
class OrderIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("orderdb")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:9092");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @Transactional
    void createOrder_ShouldReturnCreatedOrder_WhenValidRequest() throws Exception {
        // Given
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

        // When & Then
        mockMvc.perform(post("/orders")
                .header("X-User-Id", UUID.randomUUID().toString())
                .header("X-User-Roles", "USER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.total").value(37.98))
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items[0].dishName").value("Pizza Margherita"));
    }

    @Test
    void createOrder_ShouldReturnUnauthorized_WhenNoUserHeader() throws Exception {
        OrderItemDto itemDto = new OrderItemDto(
                UUID.randomUUID(),
                "Test Dish",
                new BigDecimal("10.00"),
                1
        );
        // Given
        OrderRequestDto request = new OrderRequestDto(
                UUID.randomUUID(),
                "CREDIT_CARD",
                List.of(itemDto)
        );

        // When & Then
        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    void listOrders_ShouldReturnUserOrders_WhenUserAuthenticated() throws Exception {
        // Given
        UUID userId = UUID.randomUUID();

        // When & Then
        mockMvc.perform(get("/orders")
                .header("X-User-Id", userId.toString())
                .header("X-User-Roles", "USER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @Transactional
    void listOrders_ShouldReturnAllOrders_WhenAdminAuthenticated() throws Exception {
        // Given
        UUID adminId = UUID.randomUUID();

        // When & Then
        mockMvc.perform(get("/orders")
                .header("X-User-Id", adminId.toString())
                .header("X-User-Roles", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @Transactional
    void updateOrderStatus_ShouldUpdateStatus_WhenAdminUser() throws Exception {
        // First create an order
        UUID userId = UUID.randomUUID();
        UUID restaurantId = UUID.randomUUID();
        OrderItemDto itemDto = new OrderItemDto(
                UUID.randomUUID(),
                "Test Dish",
                new BigDecimal("10.00"),
                1
        );
        
        OrderRequestDto createRequest = new OrderRequestDto(
                restaurantId,
                "CREDIT_CARD",
                List.of(itemDto)
        );

        String response = mockMvc.perform(post("/orders")
                .header("X-User-Id", userId.toString())
                .header("X-User-Roles", "USER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract order ID from response
        String orderId = objectMapper.readTree(response).get("id").asText();

        // Update order status
        mockMvc.perform(put("/orders/{id}/status", orderId)
                .header("X-User-Id", UUID.randomUUID().toString())
                .header("X-User-Roles", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"CONFIRMED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @Transactional
    void generateReceipt_ShouldReturnPdf_WhenOrderExists() throws Exception {
        // First create an order
        UUID userId = UUID.randomUUID();
        UUID restaurantId = UUID.randomUUID();
        OrderItemDto itemDto = new OrderItemDto(
                UUID.randomUUID(),
                "Test Dish",
                new BigDecimal("10.00"),
                1
        );
        
        OrderRequestDto createRequest = new OrderRequestDto(
                restaurantId,
                "CREDIT_CARD",
                List.of(itemDto)
        );

        String response = mockMvc.perform(post("/orders")
                .header("X-User-Id", userId.toString())
                .header("X-User-Roles", "USER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract order ID from response
        String orderId = objectMapper.readTree(response).get("id").asText();

        // Generate receipt
        mockMvc.perform(get("/orders/{id}/receipt", orderId)
                .header("X-User-Id", userId.toString())
                .header("X-User-Roles", "USER"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().exists("Content-Disposition"));
    }
}
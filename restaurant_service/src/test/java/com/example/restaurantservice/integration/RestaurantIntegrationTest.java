// src/test/java/com/example/restaurantservice/integration/RestaurantIntegrationTest.java
package com.example.restaurantservice.integration;

import com.example.restaurantservice.domain.Restaurant;
import com.example.restaurantservice.repository.RestaurantRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RestaurantIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Test
    @DisplayName("POST /api/restaurants (admin) -> saved to DB and returned")
    void createRestaurant() throws Exception {
        String payload = """
            {
                "name": "Integration R1",
                "cuisine": "Thai",
                "neighborhood": "Center",
                "avgDeliveryMinutes": 25
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload)
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("admin", "adminpass")))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name", is("Integration R1")));
    }

    @Test
    @DisplayName("GET /api/restaurants/{id} returns saved restaurant")
    void getById() throws Exception {
        // Исправлено: использование Builder вместо конструктора
        Restaurant restaurant = Restaurant.builder()
                .id(1L)
                .name("Test Restaurant")
                .cuisine("Rome")
                .address("Center")
                .avgDeliveryMinutes(23)
                .rating(4.7)
                .ratingCount(9)
                .build();

        restaurant = restaurantRepository.save(restaurant);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/restaurants/" + restaurant.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(restaurant.getId().intValue())))
                .andExpect(jsonPath("$.name", is("ById R")));
    }
}
package com.example.restaurantservice;

import com.example.restaurantservice.domain.Restaurant;
import com.example.restaurantservice.dto.RestaurantRequestDto;

import java.util.concurrent.atomic.AtomicLong;

public class TestDataFactory {
    private static final AtomicLong COUNTER = new AtomicLong(1);

    public static RestaurantRequestDto restaurantRequest() {
        return RestaurantRequestDto.builder()
                .name("Restaurant " + COUNTER.getAndIncrement())
                .cuisine("Italian")
                .neighborhood("Downtown")
                .avgDeliveryMinutes(30)
                .build();
    }

    public static Restaurant restaurantEntity() {
        return Restaurant.builder()
                .id(1L)
                .name("Test Restaurant")
                .cuisine("Italian")
                .address("Center")
                .avgDeliveryMinutes(20)
                .rating(4.5)
                .ratingCount(10)
                .build();
    }
}
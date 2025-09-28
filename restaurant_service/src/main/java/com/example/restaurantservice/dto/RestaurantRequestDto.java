package com.example.restaurantservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class RestaurantRequestDto {
    @NotBlank
    private String name;
    private String cuisine;
    private String neighborhood;
    @Min(0)
    private Integer avgDeliveryMinutes;

    // Private constructor for builder
    private RestaurantRequestDto(String name, String cuisine, String neighborhood, Integer avgDeliveryMinutes) {
        this.name = name;
        this.cuisine = cuisine;
        this.neighborhood = neighborhood;
        this.avgDeliveryMinutes = avgDeliveryMinutes;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getCuisine() {
        return cuisine;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public Integer getAvgDeliveryMinutes() {
        return avgDeliveryMinutes;
    }

    // Static builder method
    public static RestaurantRequestDtoBuilder builder() {
        return new RestaurantRequestDtoBuilder();
    }

    // Builder class
    public static class RestaurantRequestDtoBuilder {
        private String name;
        private String cuisine;
        private String neighborhood;
        private Integer avgDeliveryMinutes;

        public RestaurantRequestDtoBuilder name(String name) {
            this.name = name;
            return this;
        }

        public RestaurantRequestDtoBuilder cuisine(String cuisine) {
            this.cuisine = cuisine;
            return this;
        }

        public RestaurantRequestDtoBuilder neighborhood(String neighborhood) {
            this.neighborhood = neighborhood;
            return this;
        }

        public RestaurantRequestDtoBuilder avgDeliveryMinutes(Integer avgDeliveryMinutes) {
            this.avgDeliveryMinutes = avgDeliveryMinutes;
            return this;
        }

        public RestaurantRequestDto build() {
            return new RestaurantRequestDto(name, cuisine, neighborhood, avgDeliveryMinutes);
        }
    }
}
package com.example.restaurantservice.service;

import com.example.restaurantservice.dto.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RestaurantService {
    RestaurantDto create(RestaurantRequestDto req);
    RestaurantDto update(Long id, RestaurantRequestDto req);
    void delete(Long id);
    RestaurantDto getById(Long id);
    Page<RestaurantDto> list(String cuisine, String neighborhood, Double minRating, Pageable pageable);
    ReviewDto addReview(Long restaurantId, ReviewRequestDto req);
}

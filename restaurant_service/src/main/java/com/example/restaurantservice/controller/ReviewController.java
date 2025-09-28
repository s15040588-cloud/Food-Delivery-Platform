package com.example.restaurantservice.controller;

import com.example.restaurantservice.dto.ReviewDto;
import com.example.restaurantservice.dto.ReviewRequestDto;
import com.example.restaurantservice.service.RestaurantService;
import com.example.restaurantservice.service.RestaurantServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/reviews")
public class ReviewController {

    private final RestaurantService restaurantService;

    public ReviewController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto addReview(@PathVariable Long restaurantId, @Valid @RequestBody ReviewRequestDto dto) {
        return restaurantService.addReview(restaurantId, dto);
    }
}

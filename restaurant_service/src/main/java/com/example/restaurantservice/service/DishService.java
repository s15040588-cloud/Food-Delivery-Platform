package com.example.restaurantservice.service;

import com.example.restaurantservice.dto.*;

import java.util.List;

public interface DishService {
    DishDto create(Long restaurantId, DishRequestDto dto, String imageUrl);
    DishDto update(Long restaurantId, Long dishId, DishRequestDto dto, String imageUrl);
    void delete(Long restaurantId, Long dishId);
    List<DishDto> getDishes(Long restaurantId);
}

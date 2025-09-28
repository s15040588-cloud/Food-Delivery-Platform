package com.example.restaurantservice.controller;

import com.example.restaurantservice.dto.*;
import com.example.restaurantservice.service.DishService;
import com.example.restaurantservice.service.DishServiceImpl;
import com.example.restaurantservice.service.RestaurantService;
import com.example.restaurantservice.service.RestaurantServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/restaurants")
@PreAuthorize("hasRole('ADMIN')")
public class AdminRestaurantController {

    private final RestaurantService restaurantService;
    private final DishService dishService;

    public AdminRestaurantController(RestaurantService restaurantService, DishService dishService) {
        this.restaurantService = restaurantService;
        this.dishService = dishService;
    }

    @PostMapping
    public ResponseEntity<RestaurantDto> create(@Valid @RequestBody RestaurantRequestDto req) {
        RestaurantDto dto = restaurantService.create(req);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RestaurantDto> update(@PathVariable Long id, @Valid @RequestBody RestaurantRequestDto req) {
        RestaurantDto dto = restaurantService.update(id, req);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        restaurantService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ---- dishes ----
    @PostMapping("/{id}/dishes")
    public ResponseEntity<DishDto> createDish(@PathVariable Long id, @Valid @RequestBody DishRequestDto req,
                                              @RequestParam(required = false) String imageUrl) {
        DishDto dto = dishService.create(id, req, imageUrl);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}/dishes/{dishId}")
    public ResponseEntity<DishDto> updateDish(@PathVariable Long id, @PathVariable Long dishId,
                                              @Valid @RequestBody DishRequestDto req,
                                              @RequestParam(required = false) String imageUrl) {
        DishDto dto = dishService.update(id, dishId, req, imageUrl);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}/dishes/{dishId}")
    public ResponseEntity<Void> deleteDish(@PathVariable Long id, @PathVariable Long dishId) {
        dishService.delete(id, dishId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/dishes")
    public ResponseEntity<List<DishDto>> listDishes(@PathVariable Long id) {
        return ResponseEntity.ok(dishService.getDishes(id));
    }
}

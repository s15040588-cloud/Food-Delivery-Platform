package com.example.restaurantservice.controller;

import com.example.restaurantservice.adapter.filestorage.FileStorageService;
import com.example.restaurantservice.dto.*;
import com.example.restaurantservice.service.DishService;
import com.example.restaurantservice.service.RestaurantService;
import com.example.restaurantservice.service.RestaurantServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public Page<RestaurantDto> list(
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) String neighborhood,
            @RequestParam(required = false) Double minRating,
            @PageableDefault Pageable pageable) {
        return restaurantService.list(cuisine, neighborhood, minRating, pageable);
    }

    @GetMapping("/{id}")
    public RestaurantDto getById(@PathVariable Long id) {
        return restaurantService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantDto create(@Valid @RequestBody RestaurantRequestDto dto) {
        return restaurantService.create(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RestaurantDto update(@PathVariable Long id, @Valid @RequestBody RestaurantRequestDto dto) {
        return restaurantService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        restaurantService.delete(id);
    }
}

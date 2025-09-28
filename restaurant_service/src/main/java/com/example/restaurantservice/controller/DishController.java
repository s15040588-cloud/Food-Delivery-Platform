package com.example.restaurantservice.controller;

import com.example.restaurantservice.adapter.filestorage.FileStorageService;
import com.example.restaurantservice.adapter.filestorage.LocalFileStorageService;
import com.example.restaurantservice.dto.DishDto;
import com.example.restaurantservice.dto.DishRequestDto;
import com.example.restaurantservice.service.DishService;
import com.example.restaurantservice.service.DishServiceImpl;
import com.example.restaurantservice.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/dishes")
public class DishController {

    private final DishService dishService ;
    private final FileStorageService fileStorageService;

    public DishController(DishService dishService, FileStorageService fileStorageService) {
        this.dishService = dishService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public List<DishDto> getDishes(@PathVariable Long restaurantId) {
        return dishService.getDishes(restaurantId);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public DishDto create(
            @PathVariable Long restaurantId,
            @Valid @RequestPart DishRequestDto dto,
            @RequestPart(required = false) MultipartFile image) throws IOException {
        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = fileStorageService.store(image, "dishes");
        }
        return dishService.create(restaurantId, dto, imageUrl);
    }

    @PutMapping("/{dishId}")
    @PreAuthorize("hasRole('ADMIN')")
    public DishDto update(
            @PathVariable Long restaurantId,
            @PathVariable Long dishId,
            @Valid @RequestPart DishRequestDto dto,
            @RequestPart(required = false) MultipartFile image) throws IOException {
        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = fileStorageService.store(image, "dishes");
        }
        return dishService.update(restaurantId, dishId, dto, imageUrl);
    }

    @DeleteMapping("/{dishId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long restaurantId, @PathVariable Long dishId) {
        dishService.delete(restaurantId, dishId);
    }

    @PostMapping("/{dishId}/image")
    @PreAuthorize("hasRole('ADMIN')")
    public DishDto uploadImage(@PathVariable Long restaurantId, @PathVariable Long dishId,
                               @RequestParam("file") MultipartFile file) throws IOException {
        String imageUrl = fileStorageService.store(file, "dishes");
        return dishService.update(restaurantId, dishId, null, imageUrl);
    }
}

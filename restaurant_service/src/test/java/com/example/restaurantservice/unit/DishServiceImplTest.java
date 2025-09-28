// src/test/java/com/example/restaurantservice/unit/DishServiceImplTest.java
package com.example.restaurantservice.unit;

import com.example.restaurantservice.domain.Dish;
import com.example.restaurantservice.domain.Restaurant;
import com.example.restaurantservice.dto.DishDto;
import com.example.restaurantservice.dto.DishRequestDto;
import com.example.restaurantservice.mapper.DishMapper;
import com.example.restaurantservice.repository.DishRepository;
import com.example.restaurantservice.repository.RestaurantRepository;
import com.example.restaurantservice.service.DishServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DishServiceImplTest {

    @Mock
    DishRepository dishRepository;

    @Mock
    RestaurantRepository restaurantRepository;

    @Mock
    DishMapper dishMapper;

    @InjectMocks
    DishServiceImpl dishService;

    @Test
    @DisplayName("create: success - maps and returns dto")
    void create_success() {
        Long restId = 1L;

        DishRequestDto req = DishRequestDto.builder()
                .name("Pasta")
                .description("Nice")
                .price(new BigDecimal("10.50"))
                .build();

        Restaurant rest = Restaurant.builder().id(restId).name("R").build();
        when(restaurantRepository.findById(restId)).thenReturn(Optional.of(rest));

        Dish saved = new Dish();
        saved.setId(5L);
        saved.setName(req.getName());
        saved.setDescription(req.getDescription());
        saved.setPrice(req.getPrice());
        saved.setRestaurant(rest);
        when(dishRepository.save(any(Dish.class))).thenReturn(saved);

        DishDto dto = DishDto.builder().id(5L).name("Pasta").price(req.getPrice()).build();
        when(dishMapper.toDto(saved)).thenReturn(dto);

        DishDto res = dishService.create(restId, req, "/files/dishes/1.png");

        assertNotNull(res);
        assertEquals(5L, res.getId());
        assertEquals("Pasta", res.getName());
        verify(restaurantRepository).findById(restId);
        verify(dishRepository).save(any(Dish.class));
    }

    @Test
    @DisplayName("create: restaurant not found -> EntityNotFoundException")
    void create_rest_not_found() {
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () ->
                dishService.create(99L, new DishRequestDto(), null));
    }
}
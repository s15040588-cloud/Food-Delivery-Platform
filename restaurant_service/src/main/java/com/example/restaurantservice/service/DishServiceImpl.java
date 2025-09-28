package com.example.restaurantservice.service;

import com.example.restaurantservice.domain.Dish;
import com.example.restaurantservice.domain.Restaurant;
import com.example.restaurantservice.dto.DishDto;
import com.example.restaurantservice.dto.DishRequestDto;
import com.example.restaurantservice.mapper.DishMapper;
import com.example.restaurantservice.repository.DishRepository;
import com.example.restaurantservice.repository.RestaurantRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class DishServiceImpl implements DishService {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;
    private final DishMapper dishMapper;

    // Явный конструктор — решение проблем "might not have been initialized"
    public DishServiceImpl(DishRepository dishRepository,
                           RestaurantRepository restaurantRepository,
                           DishMapper dishMapper) {
        this.dishRepository = Objects.requireNonNull(dishRepository, "dishRepository");
        this.restaurantRepository = Objects.requireNonNull(restaurantRepository, "restaurantRepository");
        this.dishMapper = Objects.requireNonNull(dishMapper, "dishMapper");
    }

    @Override
    public DishDto create(Long restaurantId, DishRequestDto dto, String imageUrl) {
        Restaurant r = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant not found, id=" + restaurantId));

        // Если mapper возвращает null — защитимся
        Dish d = (dto == null) ? new Dish() : dishMapper.toEntity(dto);
        if (d == null) d = new Dish();

        // Некоторые DTO/Mapper могут не заполнять поля — ставим из dto напрямую
        if (dto != null) {
            // Эти вызовы требуют, чтобы DTO имел getName/getDescription/getPrice.
            d.setName(dto.getName());
            d.setDescription(dto.getDescription());
            d.setPrice(dto.getPrice());
        }

        d.setImageUrl(imageUrl);
        d.setRestaurant(r);
        Dish saved = dishRepository.save(d);
        return dishMapper.toDto(saved);
    }

    @Override
    public DishDto update(Long restaurantId, Long dishId, DishRequestDto dto, String imageUrl) {
        Dish d = dishRepository.findById(dishId)
                .orElseThrow(() -> new EntityNotFoundException("Dish not found, id=" + dishId));

        Restaurant r = d.getRestaurant();
        if (r == null || !restaurantId.equals(r.getId())) {
            throw new IllegalArgumentException("Dish does not belong to restaurant id=" + restaurantId);
        }

        if (dto != null) {
            d.setName(dto.getName());
            d.setDescription(dto.getDescription());
            d.setPrice(dto.getPrice());
        }
        if (imageUrl != null) d.setImageUrl(imageUrl);

        Dish saved = dishRepository.save(d);
        return dishMapper.toDto(saved);
    }

    @Override
    public void delete(Long restaurantId, Long dishId) {
        Dish d = dishRepository.findById(dishId)
                .orElseThrow(() -> new EntityNotFoundException("Dish not found, id=" + dishId));
        Restaurant r = d.getRestaurant();
        if (r == null || !restaurantId.equals(r.getId())) {
            throw new IllegalArgumentException("Dish does not belong to restaurant id=" + restaurantId);
        }
        dishRepository.delete(d);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DishDto> getDishes(Long restaurantId) {
        return dishRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(dishMapper::toDto)
                .collect(Collectors.toList());
    }
}

// src/main/java/com/example/restaurantservice/service/RestaurantServiceImpl.java
package com.example.restaurantservice.service;

import com.example.restaurantservice.domain.Restaurant;
import com.example.restaurantservice.domain.Review;
import com.example.restaurantservice.dto.RestaurantDto;
import com.example.restaurantservice.dto.RestaurantRequestDto;
import com.example.restaurantservice.dto.ReviewDto;
import com.example.restaurantservice.dto.ReviewRequestDto;
import com.example.restaurantservice.mapper.RestaurantMapper;
import com.example.restaurantservice.mapper.ReviewMapper;
import com.example.restaurantservice.repository.RestaurantRepository;
import com.example.restaurantservice.repository.ReviewRepository;
import com.example.restaurantservice.spec.RestaurantSpecs;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final ReviewRepository reviewRepository;
    private final RestaurantMapper restaurantMapper;
    private final ReviewMapper reviewMapper;

    @Override
    public RestaurantDto create(RestaurantRequestDto req) {
        Restaurant restaurant = restaurantMapper.toEntity(req);
        restaurant.setRating(0.0);
        restaurant.setRatingCount(0);
        restaurant = restaurantRepository.save(restaurant);
        return restaurantMapper.toDto(restaurant);
    }

    @Override
    public RestaurantDto update(Long id, RestaurantRequestDto req) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant not found"));
        restaurantMapper.updateFromDto(req, restaurant);
        restaurant = restaurantRepository.save(restaurant);
        return restaurantMapper.toDto(restaurant);
    }

    @Override
    public void delete(Long id) {
        restaurantRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantDto getById(Long id) {
        return restaurantRepository.findById(id)
                .map(restaurantMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant not found"));
    }

    @Override
    public Page<RestaurantDto> list(String cuisine, String neighborhood, Double minRating, Pageable pageable) {
        Specification<Restaurant> spec = Specification.where(null);

        if (cuisine != null && !cuisine.isBlank()) {
            spec = spec.and(RestaurantSpecs.hasCuisine(cuisine));
        }

        if (neighborhood != null && !neighborhood.isBlank()) {
            spec = spec.and(RestaurantSpecs.inNeighborhood(neighborhood));
        }

        if (minRating != null) {
            spec = spec.and(RestaurantSpecs.minRating(minRating));
        }

        return restaurantRepository.findAll(spec, pageable)
                .map(restaurantMapper::toDto);
    }

    @Override
    public ReviewDto addReview(Long restaurantId, ReviewRequestDto req) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant not found"));

        Review review = reviewMapper.toEntity(req);
        review.setRestaurant(restaurant);
        review = reviewRepository.save(review);

        // Recalculate rating safely
        int prevCount = restaurant.getRatingCount() == null ? 0 : restaurant.getRatingCount();
        double prevRating = restaurant.getRating() == null ? 0.0 : restaurant.getRating();
        int newCount = prevCount + 1;
        double newRating = ((prevRating * prevCount) + req.getRating()) / newCount;

        restaurant.setRatingCount(newCount);
        restaurant.setRating(newRating);
        restaurantRepository.save(restaurant);

        return reviewMapper.toDto(review);
    }
}
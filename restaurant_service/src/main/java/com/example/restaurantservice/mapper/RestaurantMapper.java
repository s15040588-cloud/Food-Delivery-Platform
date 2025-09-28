package com.example.restaurantservice.mapper;

import com.example.restaurantservice.domain.Restaurant;
import com.example.restaurantservice.dto.RestaurantDto;
import com.example.restaurantservice.dto.RestaurantRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RestaurantMapper {
    RestaurantDto toDto(Restaurant r);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dishes", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "rating", ignore = true)
    @Mapping(target = "ratingCount", ignore = true)
    Restaurant toEntity(RestaurantRequestDto dto);

    // For updates
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dishes", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "rating", ignore = true)
    @Mapping(target = "ratingCount", ignore = true)
    void updateFromDto(RestaurantRequestDto dto, @MappingTarget Restaurant entity);
}

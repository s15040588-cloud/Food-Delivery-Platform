package com.example.restaurantservice.mapper;

import com.example.restaurantservice.domain.Review;
import com.example.restaurantservice.dto.ReviewDto;
import com.example.restaurantservice.dto.ReviewRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewMapper {
    ReviewDto toDto(Review r);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "restaurant", ignore = true)
    Review toEntity(ReviewRequestDto req);
}


package com.example.restaurantservice.mapper;

import com.example.restaurantservice.domain.Dish;
import com.example.restaurantservice.dto.DishDto;
import com.example.restaurantservice.dto.DishRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DishMapper {
    DishDto toDto(Dish d);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "restaurant", ignore = true)
    Dish toEntity(DishRequestDto req);
}

package com.food.delivery.user.user;

import com.food.delivery.user.dto.AddressDto;
import com.food.delivery.user.model.Address;

public class AddressMapper {
    public static AddressDto toDto(Address a) {
        if (a == null) return null;
        AddressDto dto = new AddressDto();
        dto.setId(a.getId());
        dto.setCity(a.getCity());
        dto.setStreet(a.getStreet());
        dto.setBuilding(a.getBuilding());
        dto.setPostalCode(a.getPostalCode());
        return dto;
    }

    public static Address toEntity(AddressDto dto) {
        if (dto == null) return null;
        Address a = new Address();
        a.setId(dto.getId());
        a.setCity(dto.getCity());
        a.setStreet(dto.getStreet());
        a.setBuilding(dto.getBuilding());
        a.setPostalCode(dto.getPostalCode());
        return a;
    }
}

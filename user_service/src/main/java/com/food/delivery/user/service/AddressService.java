package com.food.delivery.user.service;

import com.food.delivery.user.dto.AddressDto;

import java.util.List;

public interface AddressService {
    AddressDto createAddress(Long userId, AddressDto dto);
    List<AddressDto> getAddresses(Long userId);
    AddressDto getAddress(Long userId, Long addressId);
    AddressDto updateAddress(Long userId, Long addressId, AddressDto dto);
    void deleteAddress(Long userId, Long addressId);
}

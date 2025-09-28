package com.food.delivery.user.controller;

import com.food.delivery.user.dto.AddressDto;
import com.food.delivery.user.service.AddressService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/auth/users/{userId}/addresses")
@SecurityRequirement(name = "Bearer Authentication")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    public ResponseEntity<AddressDto> create(@PathVariable Long userId,
                                             @Valid @RequestBody AddressDto dto) {
        AddressDto created = addressService.createAddress(userId, dto);
        URI location = URI.create(String.format("/api/auth/users/%d/addresses/%d", userId, created.getId()));
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<AddressDto>> listAll(@PathVariable Long userId) {
        return ResponseEntity.ok(addressService.getAddresses(userId));
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressDto> getOne(@PathVariable Long userId, @PathVariable Long addressId) {
        return ResponseEntity.ok(addressService.getAddress(userId, addressId));
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressDto> update(@PathVariable Long userId,
                                             @PathVariable Long addressId,
                                             @Valid @RequestBody AddressDto dto) {
        return ResponseEntity.ok(addressService.updateAddress(userId, addressId, dto));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> delete(@PathVariable Long userId, @PathVariable Long addressId) {
        addressService.deleteAddress(userId, addressId);
        return ResponseEntity.noContent().build();
    }
}

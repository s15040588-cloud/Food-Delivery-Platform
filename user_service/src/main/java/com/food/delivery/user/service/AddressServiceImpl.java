package com.food.delivery.user.service;

import com.food.delivery.user.dto.AddressDto;
import com.food.delivery.user.model.Address;
import com.food.delivery.user.model.User;
import com.food.delivery.user.repository.AddressRepository;
import com.food.delivery.user.repository.UserRepository;
import com.food.delivery.user.user.AddressMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressServiceImpl(AddressRepository addressRepository,
                              UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUserEntity() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            return null;
        }
        return userRepository.findByEmail(auth.getName()).orElse(null);
    }

    private void ensureOwnerOrAdmin(Long targetUserId) {
        User current = getCurrentUserEntity();
        if (current == null) {
            throw new AccessDeniedException("Not authenticated");
        }
        boolean isAdmin = current.getRoles().stream()
                .anyMatch(r -> "ROLE_ADMIN".equals(r.getName()));
        if (!isAdmin && !current.getId().equals(targetUserId)) {
            throw new AccessDeniedException("Access denied: not owner or admin");
        }
    }

    @Override
    public AddressDto createAddress(Long userId, AddressDto dto) {
        ensureOwnerOrAdmin(userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Address a = AddressMapper.toEntity(dto);
        a.setUser(user);
        Address saved = addressRepository.save(a);
        return AddressMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressDto> getAddresses(Long userId) {
        ensureOwnerOrAdmin(userId);
        return addressRepository.findByUserId(userId)
                .stream()
                .map(AddressMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AddressDto getAddress(Long userId, Long addressId) {
        ensureOwnerOrAdmin(userId);
        Address addr = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Address not found"));
        return AddressMapper.toDto(addr);
    }

    @Override
    public AddressDto updateAddress(Long userId, Long addressId, AddressDto dto) {
        ensureOwnerOrAdmin(userId);
        Address addr = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Address not found"));
        addr.setCity(dto.getCity());
        addr.setStreet(dto.getStreet());
        addr.setBuilding(dto.getBuilding());
        addr.setPostalCode(dto.getPostalCode());
        Address saved = addressRepository.save(addr);
        return AddressMapper.toDto(saved);
    }

    @Override
    public void deleteAddress(Long userId, Long addressId) {
        ensureOwnerOrAdmin(userId);
        Address addr = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Address not found"));
        addressRepository.delete(addr);
    }
}

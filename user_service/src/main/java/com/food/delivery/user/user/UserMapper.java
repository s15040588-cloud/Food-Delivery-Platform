package com.food.delivery.user.user;

import com.food.delivery.user.dto.UserDto;
import com.food.delivery.user.dto.UserRegisterDto;
import com.food.delivery.user.model.Role;
import com.food.delivery.user.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserMapper {

    private final PasswordEncoder passwordEncoder;

    public UserMapper(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public User toEntity(UserRegisterDto dto) {
        User u = new User();
        u.setEmail(dto.getEmail());
        u.setUsername(dto.getUsername());
        u.setPassword(dto.getPassword());
        u.setFirstName(dto.getFirstName());
        u.setLastName(dto.getLastName());
        return u;
    }

    public static com.food.delivery.user.dto.UserDto toDto(User user) {
        if (user == null) return null;

        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());

        if (user.getRoles() != null) {
            dto.setRoles(user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet()));
        }

        if (user.getAddresses() != null) {
            dto.setAddresses(user.getAddresses().stream()
                    .map(AddressMapper::toDto)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    public void updateUserFromProfile(User user, com.food.delivery.user.dto.UserProfileDto dto) {
        if (user == null || dto == null) return;
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getUserName());
    }

    public static com.food.delivery.user.dto.AuthResponseDto toAuthResponse(String token, long expiresIn) {
        return com.food.delivery.user.dto.AuthResponseDto.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .build();
    }
}

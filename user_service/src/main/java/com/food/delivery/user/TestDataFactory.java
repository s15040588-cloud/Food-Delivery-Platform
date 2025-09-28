package com.food.delivery.user;

import com.food.delivery.user.dto.*;
import com.food.delivery.user.model.User;

import java.util.List;

public final class TestDataFactory {

    private TestDataFactory() {}

    public static UserRegisterDto userRegisterDto() {
        UserRegisterDto dto = new UserRegisterDto();
        // Эти сеттеры должны существовать в ваших DTO (обычно Lombok @Data)
        dto.setUsername("john.doe");
        dto.setEmail("john.doe@example.com");
        dto.setPassword("P@ssw0rd!");
        return dto;
    }

    public static UserLoginDto userLoginDto() {
        UserLoginDto dto = new UserLoginDto();
        dto.setEmail("johndoe@gmail.com");
        dto.setPassword("P@ssw0rd!");
        return dto;
    }

    public static UserProfileDto userProfileDto() {
        UserProfileDto dto = new UserProfileDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john.doe@example.com");
        // если есть поля oldPassword/newPassword — не забудьте добавить
        return dto;
    }

    public static UserDto userDto() {
        UserDto dto = new UserDto();
        dto.setId(1L);
        dto.setUsername("john.doe");
        dto.setEmail("john.doe@example.com");
        dto.setFirstName("John");
        dto.setLastName("Doe");
        return dto;
    }

    public static AuthResponseDto authResponseDto() {
        AuthResponseDto dto = new AuthResponseDto();
        // предполагаемые поля token и expiresIn — если ваши поля названы по-другому, замените
        try {
            dto.getClass().getMethod("setToken", String.class).invoke(dto, "fake-token-xyz");
            dto.getClass().getMethod("setExpiresIn", Long.class).invoke(dto, 3600L);
        } catch (Exception ignored) {
            // если сеттеров нет — возможно класс называется иначе; тесты используют объект как opaque
        }
        return dto;
    }

    public static User userEntity() {
        User u = new User();
        u.setId(1L);
        u.setUsername("john.doe");
        u.setEmail("john.doe@example.com");
        u.setPassword("encodedPasswordHash");
        u.setFirstName("John");
        u.setLastName("Doe");
        return u;
    }

    public static List<UserDto> userDtoList() {
        return List.of(userDto());
    }
}

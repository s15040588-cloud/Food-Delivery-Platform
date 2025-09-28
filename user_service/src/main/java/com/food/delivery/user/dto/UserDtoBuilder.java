package com.food.delivery.user.dto;

public class UserDtoBuilder {
    private final UserDto dto = new UserDto();

    public UserDtoBuilder id(Long id) { dto.setId(id); return this; }
    public UserDtoBuilder username(String username) { dto.setUsername(username); return this; }
    public UserDtoBuilder email(String email) { dto.setEmail(email); return this; }
    public UserDtoBuilder firstName(String firstName) { dto.setFirstName(firstName); return this; }
    public UserDtoBuilder lastName(String lastName) { dto.setLastName(lastName); return this; }

    public UserDto build() { return dto; }
}

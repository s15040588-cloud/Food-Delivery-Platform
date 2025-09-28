package com.food.delivery.user.service;

import com.food.delivery.user.dto.AuthResponseDto;
import com.food.delivery.user.dto.UserDto;
import com.food.delivery.user.dto.UserLoginDto;
import com.food.delivery.user.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User create(User user);                 // создать пользователя
    Optional<User> getById(Long id);        // получить по id
    List<UserDto> getAll();                    // получить всех
    User update(Long id, User user);        // обновить пользователя
    void delete(Long id);                   // удалить
    AuthResponseDto login(UserLoginDto loginDto);

    User register(User user);

}
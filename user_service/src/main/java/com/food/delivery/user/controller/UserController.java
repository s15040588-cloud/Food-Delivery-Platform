package com.food.delivery.user.controller;

import com.food.delivery.user.dto.*;
import com.food.delivery.user.model.User;
import com.food.delivery.user.service.UserService;
import com.food.delivery.user.user.UserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@Validated
@RequiredArgsConstructor
public class UserController {

    // Сделать final — Lombok сгенерирует конструктор автоматически
    private final UserService userService;
    private final UserMapper userMapper;

    /**
      Регистрация нового пользователя.
      Вход: UserRegisterDto
      Выход: созданный UserDto (201 Created)
     */
    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody UserRegisterDto dto) {
        User entity = userMapper.toEntity(dto);
        User saved = userService.register(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toDto(saved));
    }


    /**
      Логин / аутентификация.
      Вход: UserLoginDto
      Выход: AuthResponseDto (например token + expiresIn)
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody UserLoginDto loginDto) {
        AuthResponseDto auth = userService.login(loginDto);
        return ResponseEntity.ok(auth);
    }


    /**
      Получить всех пользователей (возвращает List<UserDto> из сервиса).
      (Если у тебя в сервисе возвращается List<UserDto> — используем напрямую)
     */


     // Получить пользователя по id -> возвращаем UserDto или 404.

    @GetMapping("/users/{id}")
    public ResponseEntity<UserDto> getById(@PathVariable("id") Long id) {
        Optional<User> opt = userService.getById(id);
        return opt
                .map(user -> ResponseEntity.ok(userMapper.toDto(user)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
      Обновление профиля пользователя.
      Используем маппер чтобы обновить entity из DTO (userMapper.updateUserFromProfile)
      и затем сохраняем через сервис (userService.update).

      Важно: Логика валидации старого пароля / кодирования нового пароля должна быть
      реализована в сервисе (UserServiceImpl). Здесь мы только применяем DTO к сущности и просим сервис сохранить.
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<UserDto> updateProfile(@PathVariable("id") Long id,
                                                 @Valid @RequestBody UserProfileDto profileDto) {
        // получаем существующую сущность

        Optional<User> opt = userService.getById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = opt.get();

        // Обновляем поля в сущности через маппер (не сохраняем здесь!)
        userMapper.updateUserFromProfile(user, profileDto);

        // сервис отвечает за сохранение и дополнительную логику (смена пароля и т.д.)
        User saved = userService.update(id, user);

        return ResponseEntity.ok(userMapper.toDto(saved));
    }


    @GetMapping("/users")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<UserDto>> getAll() {
        List<UserDto> list = userService.getAll();
        return ResponseEntity.ok(list);
    }

    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
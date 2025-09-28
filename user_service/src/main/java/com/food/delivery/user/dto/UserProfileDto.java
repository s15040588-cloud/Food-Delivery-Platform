package com.food.delivery.user.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.AssertTrue;

/**
  DTO для обновления профиля пользователя.

  Включает:
    обновление общих полей профиля (firstName/lastName/email)
    (опционально) смену пароля: oldPassword, newPassword, newPasswordConfirm

  Использование в сервисе:
     Если oldPassword == null -> обновляем только поля профиля.
     Если oldPassword != null -> проверяем старый пароль через PasswordEncoder.matches(),
     проверяем, что newPassword != null и совпадает с newPasswordConfirm,
     кодируем newPassword и сохраняем в user entity.

 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {

    @NotBlank(message = "firstName required")
    private String firstName;

    @NotBlank(message = "userName required")
    private String userName;

    @NotBlank(message = "lastName required")
    private String lastName;

    @NotBlank(message = "email required")
    @Email(message = "must be a valid email")
    private String email;

    /**
      Текущее (старое) пароль пользователя.
      Если пользователь хочет сменить пароль — он обязан прислать current/old пароль.
      Это поле НЕ является обязательным при обновлении профиля.
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String oldPassword;

    /**
      Новый пароль (опционально).
      Если указан oldPassword, то newPassword тоже должен быть указан.
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(min = 6, max = 100, message = "new password must be at least 6 characters")
    private String newPassword;

    /**
         Подтверждение нового пароля.
         Используется только для проверки совпадения.
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String newPasswordConfirm;

    /**
         Кросс-проверка: если пользователь указал хотя бы один из password-полей,
         то newPassword и newPasswordConfirm должны совпадать.

         Если oldPassword == null и newPassword == null -> возвращаем true (не меняем пароль).
         Если oldPassword != null -> проверка совпадения newPassword и newPasswordConfirm (иначе false -> 400).
     */
    @AssertTrue(message = "newPassword and newPasswordConfirm must match when changing password")
    private boolean isNewPasswordsMatching() {
        if (oldPassword == null && newPassword == null && newPasswordConfirm == null) {
            return true; // обычное обновление профиля без изменения пароля
        }
        // Если старый пароль указан, требуем оба поля newPassword и confirm и их совпадение
        if (oldPassword != null) {
            return newPassword != null
                    && newPasswordConfirm != null
                    && newPassword.equals(newPasswordConfirm);
        }
        // Если старый пароль пуст, но новые указаны — считаем это ошибкой (требуем oldPassword)
        if (newPassword != null || newPasswordConfirm != null) {
            return false;
        }
        return true;
    }



    public String getFirstName() {
        return firstName;
    }
    public String getUserName() {
        return userName;
    }
    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getOldPassword() {
        return oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public String getNewPasswordConfirm() {
        return newPasswordConfirm;
    }
}
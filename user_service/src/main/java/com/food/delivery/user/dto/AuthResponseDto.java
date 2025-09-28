package com.food.delivery.user.dto;

/**
  DTO — ответ от сервера при успешной аутентификации.
  Содержит JWT токен, тип токена (по умолчанию "Bearer") и время жизни токена.

  Реализовано без Lombok: есть статическая фабрика of(...) и ручной Builder,
  чтобы можно было вызывать AuthResponseDto.builder().token(...).expiresIn(...).build()
 */
public class AuthResponseDto {

    private String token;
    private String tokenType = "Bearer";
    private Long expiresIn; // рекомендуемая конвенция — секунды (но можно и миллисекунды, договоритесь с клиентами)

    public AuthResponseDto() { }

    public AuthResponseDto(String token, String tokenType, Long expiresIn) {
        this.token = token;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
    }

    // --- геттеры / сеттеры ---
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }

    public Long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(Long expiresIn) { this.expiresIn = expiresIn; }

    // --- удобная фабрика ---
    public static AuthResponseDto of(String token, Long expiresIn) {
        AuthResponseDto dto = new AuthResponseDto();
        dto.setToken(token);
        dto.setTokenType("Bearer");
        dto.setExpiresIn(expiresIn);
        return dto;
    }

    // --- ручной Builder (чтобы .builder() работал как с Lombok) ---
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final AuthResponseDto dto = new AuthResponseDto();

        public Builder token(String token) {
            dto.setToken(token);
            return this;
        }

        public Builder tokenType(String tokenType) {
            dto.setTokenType(tokenType);
            return this;
        }

        public Builder expiresIn(Long expiresIn) {
            dto.setExpiresIn(expiresIn);
            return this;
        }

        public AuthResponseDto build() {
            return dto;
        }
    }
}
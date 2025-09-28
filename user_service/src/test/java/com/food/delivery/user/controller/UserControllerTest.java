package com.food.delivery.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.delivery.user.dto.AuthResponseDto;
import com.food.delivery.user.dto.UserLoginDto;
import com.food.delivery.user.dto.UserRegisterDto;
import com.food.delivery.user.model.User;
import com.food.delivery.user.service.UserService;
import com.food.delivery.user.user.UserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(UserMapper.class) // используем реальную реализацию маппера
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService; // mock only service

    // Подменяем PasswordEncoder — это решает ошибку создания UserMapper в тестовом контексте
    @MockBean
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserMapper userMapper; // real mapper bean (has PasswordEncoder injected as mock)

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/auth/register - success -> 201 Created and returns UserDto")
    void register_shouldReturnCreated() throws Exception {
        UserRegisterDto registerDto = new UserRegisterDto();
        registerDto.setEmail("john@example.com");
        registerDto.setUsername("john");
        registerDto.setPassword("pass123");
        registerDto.setFirstName("John");
        registerDto.setLastName("Doe");

        // use real mapper to create entity (mapper uses mock passwordEncoder internally)
        User mappedEntity = userMapper.toEntity(registerDto);

        User saved = new User();
        saved.setId(42L);
        saved.setEmail(mappedEntity.getEmail());
        saved.setUsername(mappedEntity.getUsername());
        saved.setFirstName(mappedEntity.getFirstName());
        saved.setLastName(mappedEntity.getLastName());

        // stub only service
        doReturn(saved).when(userService).register(any(User.class));

        String payload = objectMapper.writeValueAsString(registerDto);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.username").value("john"));

        verify(userService, times(1)).register(any(User.class));
    }

    @Test
    @DisplayName("POST /api/auth/login - success -> 200 OK with token fields")
    void login_shouldReturnOk() throws Exception {
        String loginJson = "{\"email\":\"john@example.com\",\"password\":\"pass123\"}";

        AuthResponseDto authResponse = AuthResponseDto.builder()
                .token("token-abc-123")
                .tokenType("Bearer")
                .expiresIn(3600L)
                .build();

        doReturn(authResponse).when(userService).login(any(UserLoginDto.class));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token").value("token-abc-123"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));

        verify(userService, times(1)).login(any(UserLoginDto.class));
    }

    @Test
    @DisplayName("POST /api/auth/register - validation error -> 400 Bad Request")
    void register_validationError_shouldReturnBadRequest() throws Exception {
        String emptyPayload = "{}";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emptyPayload))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }
}

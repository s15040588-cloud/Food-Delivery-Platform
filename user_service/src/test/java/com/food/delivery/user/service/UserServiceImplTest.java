package com.food.delivery.user.service;

import com.food.delivery.user.dto.UserLoginDto;
import com.food.delivery.user.dto.UserProfileDto;
import com.food.delivery.user.event.EventPublisher;
import com.food.delivery.user.model.Address;
import com.food.delivery.user.model.Role;
import com.food.delivery.user.model.User;
import com.food.delivery.user.repository.AddressRepository;
import com.food.delivery.user.repository.RoleRepository;
import com.food.delivery.user.repository.UserRepository;
import com.food.delivery.user.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    UserRepository userRepository;

    @Mock
    RoleRepository roleRepository;

    @Mock
    AddressRepository addressRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    AuthenticationManager authenticationManager;

    @Mock
    JwtTokenProvider jwtTokenProvider;

    @Mock
    EventPublisher eventPublisher;

    @Mock
    EmailService emailService;

    @InjectMocks
    UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setup() {
        user = new User("john", "john@example.com", "John", "Doe", "rawpass");
        user.setId(5L);
    }

    @Test
    void create_and_getById_and_getAll_happyPath() {
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(userRepository.findAll()).thenReturn(List.of(user));

        User created = userService.create(user);
        assertEquals(user, created);

        Optional<User> found = userService.getById(5L);
        assertTrue(found.isPresent());

        var all = userService.getAll();
        assertEquals(1, all.size());
    }

    @Test
    void update_password_and_addresses() {
        User updates = new User();
        updates.setPassword("newPass");
        Address a = new Address();
        a.setCity("City");
        updates.setAddresses(List.of(a));

        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User saved = userService.update(5L, updates);
        assertEquals("encodedNewPass", saved.getPassword());
        assertEquals(1, saved.getAddresses().size());
        assertSame(saved, saved.getAddresses().get(0).getUser()); // address.user should be set
    }

    @Test
    void update_user_not_found_throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.update(99L, new User()));
        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void login_null_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.login(null));
        assertEquals("Login data is required", ex.getMessage());
    }

    @Test
    void login_success_returns_token() {
        UserLoginDto dto = new UserLoginDto("john@example.com", "pwd");
        Authentication auth = new UsernamePasswordAuthenticationToken("john@example.com", null, List.of());
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtTokenProvider.generateToken(auth)).thenReturn("token-123");
        when(jwtTokenProvider.getValidityInMs()).thenReturn(3600000L);

        var resp = userService.login(dto);
        assertNotNull(resp);
        assertEquals("token-123", resp.getToken());
        assertEquals("Bearer", resp.getTokenType());
        assertTrue(resp.getExpiresIn() > 0);
    }

    @Test
    void register_existingEmail_throws() {
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(true);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.register(user));
        assertEquals("Email is already taken", ex.getMessage());
    }

    @Test
    void register_existingUsername_throws() {
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(user.getUsername())).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.register(user));
        assertEquals("Username is already taken", ex.getMessage());
    }

    @Test
    void register_success_assigns_role_and_sends_email_and_event() {
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(user.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(user.getPassword())).thenReturn("enc");
        Role roleUser = new Role(1L, "ROLE_USER");
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(roleUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> {
            User u = i.getArgument(0);
            u.setId(100L);
            return u;
        });

        User saved = userService.register(user);
        assertEquals(100L, saved.getId());
        assertTrue(saved.getRoles().stream().anyMatch(r -> "ROLE_USER".equals(r.getName())));
        verify(emailService).sendEmail(anyString(), anyString(), anyString());
        verify(eventPublisher).publishUserRegistered(saved);
    }

    @Test
    void updatePassword_cases() {
        UserProfileDto dto = new UserProfileDto();
        dto.setOldPassword("old");
        dto.setNewPassword("new");
        dto.setNewPasswordConfirm("new");

        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old", user.getPassword())).thenReturn(true);
        when(passwordEncoder.encode("new")).thenReturn("enc-new");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.updatePassword(5L, dto);

        verify(userRepository).save(any(User.class));
        assertEquals("enc-new", user.getPassword());
    }

    @Test
    void updatePassword_user_not_found_throws() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        UserProfileDto dto = new UserProfileDto();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.updatePassword(999L, dto));
        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void updatePassword_wrong_old_password_throws() {
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        UserProfileDto dto = new UserProfileDto();
        dto.setOldPassword("wrong");
        when(passwordEncoder.matches("wrong", user.getPassword())).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.updatePassword(5L, dto));
        assertEquals("Old password is incorrect", ex.getMessage());
    }

    @Test
    void updatePassword_new_mismatch_throws() {
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        UserProfileDto dto = new UserProfileDto();
        dto.setOldPassword("old");
        dto.setNewPassword("a");
        dto.setNewPasswordConfirm("b");
        when(passwordEncoder.matches("old", user.getPassword())).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.updatePassword(5L, dto));
        assertEquals("New password and confirmation do not match", ex.getMessage());
    }
}

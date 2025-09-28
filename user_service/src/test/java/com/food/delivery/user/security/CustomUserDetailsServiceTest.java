package com.food.delivery.user.security;

import com.food.delivery.user.model.Role;
import com.food.delivery.user.model.User;
import com.food.delivery.user.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    UserRepository userRepository;

    CustomUserDetailsService service;

    @BeforeEach
    void setUp() {
        service = new CustomUserDetailsService(userRepository);
    }

    @Test
    void loadUserByUsername_foundByEmail() {
        User u = new User();
        u.setEmail("a@b.com");
        u.setPassword("pwd");
        u.setRoles(Set.of(new Role(1L, "ROLE_USER")));

        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(u));

        UserDetails ud = service.loadUserByUsername("a@b.com");
        assertEquals("a@b.com", ud.getUsername());
        assertEquals("pwd", ud.getPassword());
        assertTrue(ud.getAuthorities().stream().anyMatch(ga -> ga.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void loadUserByUsername_foundByUsername() {
        User u = new User();
        u.setEmail("a@b.com");
        u.setPassword("pwd");
        u.setRoles(Set.of(new Role(1L, "ROLE_USER")));

        when(userRepository.findByEmail("john")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(u));

        UserDetails ud = service.loadUserByUsername("john");
        assertEquals("a@b.com", ud.getUsername());
    }

    @Test
    void loadUserByUsername_notFound_throws() {
        when(userRepository.findByEmail("no")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("no")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("no"));
    }
}

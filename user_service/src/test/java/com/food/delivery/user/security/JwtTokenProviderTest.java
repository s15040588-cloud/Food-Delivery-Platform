package com.food.delivery.user.security;

import org.junit.jupiter.api.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private static final String SECRET = "01234567890123456789012345678901"; // 32 chars
    private JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        provider = new JwtTokenProvider(SECRET, 3600000L);
    }

    @Test
    void constructor_invalidSecret_throws() {
        assertThrows(IllegalArgumentException.class, () -> new JwtTokenProvider("short", 1000L));
    }

    @Test
    void generate_and_validate_and_parse() {
        Authentication auth = new UsernamePasswordAuthenticationToken("john", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
        String token = provider.generateToken(auth);
        assertNotNull(token);
        assertTrue(provider.validateToken(token));
        assertEquals("john", provider.getUsername(token));
        assertTrue(provider.getRoles(token).contains("ROLE_USER"));
    }

    @Test
    void validate_invalidToken_returnsFalse() {
        String bad = "not-a-token";
        assertFalse(provider.validateToken(bad));
    }
}

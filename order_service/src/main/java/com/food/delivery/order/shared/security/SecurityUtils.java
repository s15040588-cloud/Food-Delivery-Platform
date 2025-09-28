package com.food.delivery.order.shared.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;
import java.util.UUID;

public class SecurityUtils {
    private static final ThreadLocal<MockAuth> MOCK_AUTH = new ThreadLocal<>();

    public static void setMock(String userId, String roles) {
        MOCK_AUTH.set(new MockAuth(userId, roles));
    }

    public static void clearMock() {
        MOCK_AUTH.remove();
    }

    public static UUID getCurrentUserId() {
        MockAuth mock = MOCK_AUTH.get();
        if (mock != null) {
            return UUID.fromString(mock.userId);
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new SecurityException("Unauthorized");
        }

        try {
            return UUID.fromString(auth.getName());
        } catch (IllegalArgumentException e) {
            throw new SecurityException("Invalid user ID format");
        }
    }

    public static boolean hasRole(String role) {
        MockAuth mock = MOCK_AUTH.get();
        if (mock != null) {
            return Arrays.stream(mock.roles.split(","))
                    .map(String::trim)
                    .anyMatch(r -> r.equalsIgnoreCase(role));
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }

        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_" + role.toUpperCase()));
    }

    private record MockAuth(String userId, String roles) {}
}
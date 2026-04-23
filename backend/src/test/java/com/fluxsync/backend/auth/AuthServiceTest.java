package com.fluxsync.backend.auth;

import com.fluxsync.backend.auth.dto.LoginRequest;
import com.fluxsync.backend.auth.dto.LoginResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    @Test
    void shouldLoginWhenCredentialsAreValidAndTotpDisabled() {
        AuthService authService = new AuthService(new InMemoryUserStore());
        LoginResponse response = authService.login(new LoginRequest("admin", "admin123", null));

        assertTrue(response.authenticated());
        assertEquals("admin", response.userId());
        assertEquals("optional", response.mfa());
    }

    @Test
    void shouldRejectWhenCredentialsAreWrong() {
        AuthService authService = new AuthService(new InMemoryUserStore());
        LoginResponse response = authService.login(new LoginRequest("admin", "wrong", null));

        assertFalse(response.authenticated());
        assertEquals("invalid_credentials", response.reason());
    }
}

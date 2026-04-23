package com.fluxsync.backend.auth.dto;

public record LoginRequest(
        String userId,
        String password,
        String totpCode
) {
}

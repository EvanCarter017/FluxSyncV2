package com.fluxsync.backend.auth.dto;

public record LoginResponse(
        boolean authenticated,
        String userId,
        String mfa,
        String reason
) {
    public static LoginResponse success(String userId, String mfa) {
        return new LoginResponse(true, userId, mfa, null);
    }

    public static LoginResponse failed(String reason) {
        return new LoginResponse(false, null, null, reason);
    }
}

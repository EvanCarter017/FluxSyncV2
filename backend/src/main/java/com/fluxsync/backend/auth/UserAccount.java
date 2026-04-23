package com.fluxsync.backend.auth;

public record UserAccount(
        String userId,
        String password,
        boolean totpEnabled,
        String totpSecret
) {
    public UserAccount withTotpEnabled(boolean enabled) {
        return new UserAccount(userId, password, enabled, totpSecret);
    }

    public UserAccount withTotpSecret(String secret) {
        return new UserAccount(userId, password, totpEnabled, secret);
    }
}

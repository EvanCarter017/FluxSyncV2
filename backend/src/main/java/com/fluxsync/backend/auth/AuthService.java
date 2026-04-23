package com.fluxsync.backend.auth;

import com.fluxsync.backend.auth.dto.LoginRequest;
import com.fluxsync.backend.auth.dto.LoginResponse;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final InMemoryUserStore userStore;
    private final TotpService totpService;

    public AuthService(InMemoryUserStore userStore) {
        this.userStore = userStore;
        this.totpService = new TotpService();
    }

    public LoginResponse login(LoginRequest request) {
        UserAccount account = userStore.findByUserId(request.userId()).orElse(null);
        if (account == null || !account.password().equals(request.password())) {
            return LoginResponse.failed("invalid_credentials");
        }

        if (!account.totpEnabled()) {
            return LoginResponse.success(account.userId(), "optional");
        }

        if (request.totpCode() == null || request.totpCode().isBlank()) {
            return LoginResponse.failed("mfa_required");
        }

        if (!totpService.verifyCode(account.totpSecret(), request.totpCode())) {
            return LoginResponse.failed("invalid_totp_code");
        }

        return LoginResponse.success(account.userId(), "passed");
    }
}

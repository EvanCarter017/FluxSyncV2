package com.fluxsync.backend.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/mfa/totp")
public class TotpController {
    private final InMemoryUserStore userStore;
    private final TotpService totpService = new TotpService();

    public TotpController(InMemoryUserStore userStore) {
        this.userStore = userStore;
    }

    @PostMapping("/bootstrap")
    public ResponseEntity<Map<String, String>> bootstrap(@RequestHeader("X-User-Id") String userId) {
        UserAccount account = userStore.findByUserId(userId).orElse(null);
        if (account == null) {
            return ResponseEntity.status(404).body(Map.of("result", "user_not_found"));
        }

        String secret = account.totpSecret();
        if (secret == null || secret.isBlank()) {
            secret = totpService.newSecret();
            userStore.save(account.withTotpSecret(secret));
        }

        return ResponseEntity.ok(Map.of(
                "userId", userId,
                "enabled", String.valueOf(account.totpEnabled()),
                "secret", secret,
                "status", "totp_optional_disabled_by_default"
        ));
    }

    @PostMapping("/enable")
    public ResponseEntity<Map<String, String>> enable(@RequestHeader("X-User-Id") String userId,
                                                       @RequestBody Map<String, String> payload) {
        String code = payload.get("code");
        UserAccount account = userStore.findByUserId(userId).orElse(null);
        if (account == null || account.totpSecret() == null || !totpService.verifyCode(account.totpSecret(), code)) {
            return ResponseEntity.badRequest().body(Map.of("result", "invalid_code"));
        }
        userStore.save(account.withTotpEnabled(true));
        return ResponseEntity.ok(Map.of("result", "enabled"));
    }

    @PostMapping("/disable")
    public ResponseEntity<Map<String, String>> disable(@RequestHeader("X-User-Id") String userId,
                                                        @RequestBody Map<String, String> payload) {
        String code = payload.get("code");
        UserAccount account = userStore.findByUserId(userId).orElse(null);
        if (account == null || !account.totpEnabled() || !totpService.verifyCode(account.totpSecret(), code)) {
            return ResponseEntity.badRequest().body(Map.of("result", "invalid_code"));
        }
        userStore.save(account.withTotpEnabled(false));
        return ResponseEntity.ok(Map.of("result", "disabled"));
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, String>> verify(@RequestHeader("X-User-Id") String userId,
                                                       @RequestBody Map<String, String> payload) {
        String code = payload.get("code");
        UserAccount account = userStore.findByUserId(userId).orElse(null);
        if (account == null || !account.totpEnabled()) {
            return ResponseEntity.ok(Map.of("result", "not_required"));
        }
        boolean passed = totpService.verifyCode(account.totpSecret(), code);
        return ResponseEntity.ok(Map.of("result", passed ? "passed" : "failed"));
    }
}

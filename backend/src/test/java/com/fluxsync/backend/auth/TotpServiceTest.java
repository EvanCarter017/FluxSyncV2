package com.fluxsync.backend.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TotpServiceTest {

    @Test
    void shouldGenerateAndVerifyCodeInSameWindow() {
        TotpService service = new TotpService();
        String secret = service.newSecret();
        long nowWindow = java.time.Instant.now().getEpochSecond() / 30;
        String code = service.generateCode(secret, nowWindow);
        assertTrue(service.verifyCode(secret, code));
    }

    @Test
    void shouldRejectWrongCode() {
        TotpService service = new TotpService();
        String secret = service.newSecret();
        assertFalse(service.verifyCode(secret, "000000"));
    }
}

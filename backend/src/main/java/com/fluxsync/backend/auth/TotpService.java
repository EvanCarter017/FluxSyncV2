package com.fluxsync.backend.auth;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

public class TotpService {
    private static final long TIME_STEP_SECONDS = 30L;
    private static final int OTP_DIGITS = 6;

    public String newSecret() {
        byte[] bytes = new byte[20];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().withoutPadding().encodeToString(bytes);
    }

    public boolean verifyCode(String base64Secret, String code) {
        if (code == null || !code.matches("\\d{6}")) {
            return false;
        }
        long now = Instant.now().getEpochSecond() / TIME_STEP_SECONDS;
        for (long offset = -1; offset <= 1; offset++) {
            if (generateCode(base64Secret, now + offset).equals(code)) {
                return true;
            }
        }
        return false;
    }

    String generateCode(String base64Secret, long timeWindow) {
        try {
            byte[] secret = Base64.getDecoder().decode(base64Secret);
            byte[] counter = ByteBuffer.allocate(8).putLong(timeWindow).array();
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(secret, "HmacSHA1"));
            byte[] hash = mac.doFinal(counter);

            int offset = hash[hash.length - 1] & 0x0F;
            int binary = ((hash[offset] & 0x7F) << 24)
                    | ((hash[offset + 1] & 0xFF) << 16)
                    | ((hash[offset + 2] & 0xFF) << 8)
                    | (hash[offset + 3] & 0xFF);
            int otp = binary % (int) Math.pow(10, OTP_DIGITS);
            return String.format("%0" + OTP_DIGITS + "d", otp);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to generate TOTP", exception);
        }
    }
}

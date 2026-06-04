package com.filemanager.pro.security;

import com.filemanager.pro.ApiException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private final String secret;
    private final long tokenHours;

    public TokenService(@Value("${security.jwt-secret}") String secret, @Value("${security.token-hours}") long tokenHours) {
        this.secret = secret;
        this.tokenHours = tokenHours;
    }

    public String create(Long id, String username, String role) {
        long expires = Instant.now().plusSeconds(tokenHours * 3600).getEpochSecond();
        String payload = id + "|" + username + "|" + role + "|" + expires;
        return b64(payload) + "." + sign(payload);
    }

    public CurrentUser parse(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 2) {
                throw new ApiException("Invalid token format");
            }
            String payload = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            if (!sign(payload).equals(parts[1])) {
                throw new ApiException("Invalid token signature");
            }
            String[] fields = payload.split("\\|");
            if (fields.length != 4 || Long.parseLong(fields[3]) < Instant.now().getEpochSecond()) {
                throw new ApiException("Token expired");
            }
            return new CurrentUser(Long.parseLong(fields[0]), fields[1], fields[2]);
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException("Failed to parse token");
        }
    }

    private String b64(String value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}

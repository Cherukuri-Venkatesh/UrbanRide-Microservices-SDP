package com.klef.ms.sdp.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.ms.sdp.exception.UnauthorizedException;

@Component
public class JwtUtil {

    private final byte[] keyBytes;
    private final ObjectMapper objectMapper;

    public JwtUtil(@Value("${jwt.secret:mysecretkeymysecretkeymysecretkeymysecretkey123}") String secret,
                   ObjectMapper objectMapper) {
        this.keyBytes = decodeSecret(secret);
        this.objectMapper = objectMapper;
    }

    public AuthenticatedUser validateAndExtract(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("JWT token is missing");
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new UnauthorizedException("Invalid JWT format");
        }

        byte[] signatureBytes;
        byte[] payloadBytes;
        try {
            payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            signatureBytes = Base64.getUrlDecoder().decode(parts[2]);
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedException("Invalid Base64URL encoding in JWT");
        }

        // Verify HMAC-SHA256 signature
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keyBytes, "HmacSHA256"));
            byte[] dataToSign = (parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8);
            byte[] expectedSignature = mac.doFinal(dataToSign);

            if (!MessageDigest.isEqual(expectedSignature, signatureBytes)) {
                throw new UnauthorizedException("Invalid JWT signature");
            }
        } catch (UnauthorizedException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new UnauthorizedException("Failed to verify JWT signature: " + ex.getMessage());
        }

        // Parse claims JSON
        JsonNode payloadNode;
        try {
            payloadNode = objectMapper.readTree(payloadBytes);
        } catch (Exception ex) {
            throw new UnauthorizedException("Failed to parse JWT payload: " + ex.getMessage());
        }

        // Check expiration
        if (payloadNode.has("exp")) {
            long expSeconds = payloadNode.get("exp").asLong();
            if (System.currentTimeMillis() >= expSeconds * 1000) {
                throw new UnauthorizedException("JWT token has expired");
            }
        }

        // Extract userId
        Long userId = null;
        if (payloadNode.has("userId")) {
            userId = payloadNode.get("userId").asLong();
        } else if (payloadNode.has("id")) {
            userId = payloadNode.get("id").asLong();
        } else if (payloadNode.has("sub")) {
            String sub = payloadNode.get("sub").asText();
            try {
                userId = Long.parseLong(sub);
            } catch (NumberFormatException ignored) {
                // sub might be email or username
            }
        }

        if (userId == null) {
            throw new UnauthorizedException("JWT does not contain a valid userId claim");
        }

        // Extract role
        String role = null;
        if (payloadNode.has("role")) {
            role = payloadNode.get("role").asText();
        } else if (payloadNode.has("roles")) {
            JsonNode rolesNode = payloadNode.get("roles");
            if (rolesNode.isArray() && !rolesNode.isEmpty()) {
                role = rolesNode.get(0).asText();
            } else if (rolesNode.isTextual()) {
                role = rolesNode.asText();
            }
        }

        if (role == null || role.isBlank()) {
            throw new UnauthorizedException("JWT does not contain a valid role claim");
        }

        if (role.startsWith("ROLE_")) {
            role = role.substring(5);
        }

        return new AuthenticatedUser(userId, role.toUpperCase());
    }

    public String generateTokenForTest(Long userId, String role, long expirationMillis) {
        try {
            String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
            long nowSec = System.currentTimeMillis() / 1000;
            long expSec = nowSec + (expirationMillis / 1000);

            String payloadJson = String.format("{\"userId\":%d,\"role\":\"%s\",\"iat\":%d,\"exp\":%d}",
                    userId, role, nowSec, expSec);

            String encodedHeader = Base64.getUrlEncoder().withoutPadding().encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
            String encodedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));

            String content = encodedHeader + "." + encodedPayload;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keyBytes, "HmacSHA256"));
            byte[] signature = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
            String encodedSignature = Base64.getUrlEncoder().withoutPadding().encodeToString(signature);

            return content + "." + encodedSignature;
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate test token", ex);
        }
    }

    private byte[] decodeSecret(String secret) {
        try {
            return Base64.getDecoder().decode(secret);
        } catch (IllegalArgumentException ex) {
            return secret.getBytes(StandardCharsets.UTF_8);
        }
    }
}

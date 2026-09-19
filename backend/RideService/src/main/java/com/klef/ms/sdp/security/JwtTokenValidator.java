package com.klef.ms.sdp.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class JwtTokenValidator 
{
    private final String secret;
    private final ObjectMapper objectMapper;

    public JwtTokenValidator(
            @Value("${jwt.secret:mysecretkeymysecretkeymysecretkeymysecretkey123}") String secret,
            ObjectMapper objectMapper) 
    {
        this.secret = secret;
        this.objectMapper = objectMapper;
    }

    public boolean validateToken(String token) 
    {
        try 
        {
            parseAndValidate(token);
            return true;
        } 
        catch (Exception e) 
        {
            return false;
        }
    }

    public Map<String, Object> parseAndValidate(String token) 
    {
        if (token == null || token.isBlank()) 
        {
            throw new IllegalArgumentException("Token is null or empty");
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3) 
        {
            throw new IllegalArgumentException("Invalid JWT token format");
        }

        // 1. Verify HMAC-SHA256 signature
        verifySignature(parts[0], parts[1], parts[2]);

        // 2. Decode payload
        Map<String, Object> claims = decodePayload(parts[1]);

        // 3. Verify expiration
        if (claims.containsKey("exp")) 
        {
            long exp = ((Number) claims.get("exp")).longValue();
            long now = System.currentTimeMillis();
            long expMs = (exp < 10000000000L) ? exp * 1000 : exp;
            if (new Date(expMs).before(new Date(now))) 
            {
                throw new IllegalStateException("JWT token is expired");
            }
        }

        return claims;
    }

    public Long extractUserId(String token) 
    {
        Map<String, Object> claims = parseAndValidate(token);
        if (claims.containsKey("userId")) 
        {
            return ((Number) claims.get("userId")).longValue();
        }
        if (claims.containsKey("id")) 
        {
            return ((Number) claims.get("id")).longValue();
        }
        if (claims.containsKey("sub")) 
        {
            try 
            {
                return Long.parseLong(claims.get("sub").toString());
            } 
            catch (NumberFormatException ignored) 
            {
            }
        }
        return null;
    }

    public String extractRole(String token) 
    {
        Map<String, Object> claims = parseAndValidate(token);
        if (claims.containsKey("role")) 
        {
            return claims.get("role").toString().replaceFirst("^ROLE_", "").toUpperCase();
        }
        if (claims.containsKey("roles")) 
        {
            Object rolesObj = claims.get("roles");
            if (rolesObj instanceof java.util.List<?> list && !list.isEmpty()) 
            {
                return list.get(0).toString().replaceFirst("^ROLE_", "").toUpperCase();
            }
            return rolesObj.toString().replaceFirst("^ROLE_", "").toUpperCase();
        }
        return null;
    }

    public String extractUsername(String token) 
    {
        Map<String, Object> claims = parseAndValidate(token);
        if (claims.containsKey("sub")) 
        {
            return claims.get("sub").toString();
        }
        return null;
    }

    private void verifySignature(String headerB64, String payloadB64, String signatureB64) 
    {
        try 
        {
            Mac mac = Mac.getInstance("HmacSHA256");
            byte[] keyBytes = getSecretBytes(secret);
            SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, "HmacSHA256");
            mac.init(secretKeySpec);

            byte[] calculatedHmac = mac.doFinal((headerB64 + "." + payloadB64).getBytes(StandardCharsets.UTF_8));
            byte[] providedSignature = Base64.getUrlDecoder().decode(signatureB64);

            if (!MessageDigest.isEqual(calculatedHmac, providedSignature)) 
            {
                throw new SecurityException("Invalid JWT signature");
            }
        } 
        catch (Exception ex) 
        {
            throw new SecurityException("Signature verification failed: " + ex.getMessage(), ex);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> decodePayload(String payloadB64) 
    {
        try 
        {
            byte[] decodedBytes = Base64.getUrlDecoder().decode(payloadB64);
            return objectMapper.readValue(decodedBytes, Map.class);
        } 
        catch (Exception ex) 
        {
            throw new IllegalArgumentException("Failed to decode JWT payload: " + ex.getMessage(), ex);
        }
    }

    private byte[] getSecretBytes(String secretKey) 
    {
        try 
        {
            return Base64.getDecoder().decode(secretKey);
        } 
        catch (IllegalArgumentException ex) 
        {
            return secretKey.getBytes(StandardCharsets.UTF_8);
        }
    }
}

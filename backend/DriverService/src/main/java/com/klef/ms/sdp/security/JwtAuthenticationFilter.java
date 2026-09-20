package com.klef.ms.sdp.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.ms.sdp.exception.UnauthorizedException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * JWT Filter for DriverService.
 * Validates incoming tokens forwarded by API Gateway (issued by UserService).
 * Acts strictly as a validator — NO token generation is performed in DriverService.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final byte[] keyBytes;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(
            @Value("${jwt.secret:mysecretkeymysecretkeymysecretkeymysecretkey123}") String secret,
            ObjectMapper objectMapper) {
        this.keyBytes = decodeSecret(secret);
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        }

        if (!authorizationHeader.startsWith("Bearer ")) {
            SecurityContextHolder.clearContext();
            writeUnauthorized(response, "Invalid authorization header. Must start with Bearer");
            return;
        }

        String token = authorizationHeader.substring(7).trim();
        if (token.isEmpty()) {
            SecurityContextHolder.clearContext();
            writeUnauthorized(response, "JWT token is missing");
            return;
        }

        try {
            AuthenticatedUser authUser = validateAndExtract(token);

            List<SimpleGrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + authUser.getRole()),
                    new SimpleGrantedAuthority(authUser.getRole())
            );

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(authUser, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            try {
                filterChain.doFilter(request, response);
            } finally {
                SecurityContextHolder.clearContext();
            }
        } catch (UnauthorizedException ex) {
            SecurityContextHolder.clearContext();
            writeUnauthorized(response, ex.getMessage());
        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
            writeUnauthorized(response, "Invalid or expired JWT token: " + ex.getMessage());
        }
    }

    /**
     * Validates the incoming JWT token and extracts user claims.
     * Token generation is handled strictly by UserService.
     */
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

        // 1. Verify HMAC-SHA256 signature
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

        // 2. Parse claims JSON
        JsonNode payloadNode;
        try {
            payloadNode = objectMapper.readTree(payloadBytes);
        } catch (Exception ex) {
            throw new UnauthorizedException("Failed to parse JWT payload: " + ex.getMessage());
        }

        // 3. Check expiration
        if (payloadNode.has("exp")) {
            long expSeconds = payloadNode.get("exp").asLong();
            if (System.currentTimeMillis() >= expSeconds * 1000) {
                throw new UnauthorizedException("JWT token has expired");
            }
        }

        // 4. Extract userId (sent in 'userId' claim by UserService)
        Long userId = null;
        if (payloadNode.has("userId")) {
            userId = payloadNode.get("userId").asLong();
        } else if (payloadNode.has("id")) {
            userId = payloadNode.get("id").asLong();
        }

        if (userId == null) {
            throw new UnauthorizedException("JWT does not contain a valid userId claim");
        }

        // 5. Extract role
        String role = null;
        if (payloadNode.has("role")) {
            role = payloadNode.get("role").asText();
        } else if (payloadNode.has("roles")) {
            JsonNode rolesNode = payloadNode.get("roles");
            role = rolesNode.isArray() && !rolesNode.isEmpty() ? rolesNode.get(0).asText() : rolesNode.asText();
        }

        if (role == null || role.isBlank()) {
            throw new UnauthorizedException("JWT does not contain a valid role claim");
        }

        if (role.startsWith("ROLE_")) {
            role = role.substring(5);
        }

        return new AuthenticatedUser(userId, role.toUpperCase());
    }

    private byte[] decodeSecret(String secret) {
        try {
            return Base64.getDecoder().decode(secret);
        } catch (IllegalArgumentException ex) {
            return secret.getBytes(StandardCharsets.UTF_8);
        }
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now().toString());
        errorDetails.put("status", HttpStatus.UNAUTHORIZED.value());
        errorDetails.put("message", message);

        response.getWriter().write(objectMapper.writeValueAsString(errorDetails));
    }
}

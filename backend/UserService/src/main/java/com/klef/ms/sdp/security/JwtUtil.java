package com.klef.ms.sdp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private final Key signingKey;
    private final long expiration;

    public JwtUtil(@Value("${jwt.secret:mysecretkeymysecretkeymysecretkeymysecretkey123}") String secret,
                   @Value("${jwt.expiration:86400000}") long expiration) {
        this.signingKey = createSigningKey(secret);
        this.expiration = expiration;
    }

    /**
     * Generates a signed JWT token containing userId and role for downstream services.
     */
    public String generateToken(Long userId, String email, String role) {
        String cleanRole = role.replaceFirst("^ROLE_", "");
        Date issuedAt = new Date();

        return Jwts.builder()
                .setSubject(email)
                .claim("userId", userId)
                .claim("role", cleanRole)
                .setIssuedAt(issuedAt)
                .setExpiration(new Date(issuedAt.getTime() + expiration))
                .setId(UUID.randomUUID().toString())
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateToken(UserDetails userDetails) {
        String role = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("PASSENGER")
                .replaceFirst("^ROLE_", "");
        return generateToken(null, userDetails.getUsername(), role);
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        Claims claims = extractAllClaims(token);
        return userDetails.getUsername().equals(claims.getSubject())
                && claims.getExpiration().after(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key createSigningKey(String secret) {
        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(secret);
        } catch (IllegalArgumentException ex) {
            keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
}

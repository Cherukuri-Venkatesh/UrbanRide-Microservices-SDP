package com.klef.ms.sdp.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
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

@Component
public class JwtFilter extends OncePerRequestFilter 
{
    private final byte[] keyBytes;
    private final ObjectMapper objectMapper;

    public JwtFilter(
            @Value("${jwt.secret:mysecretkeymysecretkeymysecretkeymysecretkey123}") String secret,
            ObjectMapper objectMapper) 
    {
        this.keyBytes = decodeSecret(secret);
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException 
    {
        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || authorizationHeader.isBlank()) 
        {
            filterChain.doFilter(request, response);
            return;
        }

        if (!authorizationHeader.startsWith("Bearer ")) 
        {
            SecurityContextHolder.clearContext();
            writeUnauthorizedResponse(response, "Invalid authorization header format");
            return;
        }

        String token = authorizationHeader.substring(7).trim();
        if (token.isEmpty()) 
        {
            SecurityContextHolder.clearContext();
            writeUnauthorizedResponse(response, "Token is empty");
            return;
        }

        try 
        {
            UserPrincipal principal = validateAndExtract(token);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            filterChain.doFilter(request, response);
        } 
        catch (UnauthorizedException ex) 
        {
            SecurityContextHolder.clearContext();
            writeUnauthorizedResponse(response, ex.getMessage());
        } 
        catch (Exception ex) 
        {
            SecurityContextHolder.clearContext();
            writeUnauthorizedResponse(response, "Invalid or expired token: " + ex.getMessage());
        }
    }

    public UserPrincipal validateAndExtract(String token) 
    {
        if (token == null || token.isBlank()) 
        {
            throw new UnauthorizedException("JWT token is missing");
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3) 
        {
            throw new UnauthorizedException("Invalid JWT format");
        }

        byte[] signatureBytes;
        byte[] payloadBytes;
        try 
        {
            payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            signatureBytes = Base64.getUrlDecoder().decode(parts[2]);
        } 
        catch (IllegalArgumentException ex) 
        {
            throw new UnauthorizedException("Invalid Base64URL encoding in JWT");
        }

        try 
        {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keyBytes, "HmacSHA256"));
            byte[] dataToSign = (parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8);
            byte[] expectedSignature = mac.doFinal(dataToSign);

            if (!MessageDigest.isEqual(expectedSignature, signatureBytes)) 
            {
                throw new UnauthorizedException("Invalid JWT signature");
            }
        } 
        catch (UnauthorizedException ex) 
        {
            throw ex;
        } 
        catch (Exception ex) 
        {
            throw new UnauthorizedException("Failed to verify JWT signature: " + ex.getMessage());
        }

       
        JsonNode payloadNode;
        try 
        {
            payloadNode = objectMapper.readTree(payloadBytes);
        } 
        catch (Exception ex) 
        {
            throw new UnauthorizedException("Failed to parse JWT payload: " + ex.getMessage());
        }

        //Expiration check
        if (payloadNode.has("exp")) 
        {
            long expSeconds = payloadNode.get("exp").asLong();
            if (System.currentTimeMillis() >= expSeconds * 1000) 
            {
                throw new UnauthorizedException("JWT token has expired");
            }
        }

        //Extract userId & username
        Long userId = null;
        if (payloadNode.has("userId")) 
        {
            userId = payloadNode.get("userId").asLong();
        } 
        else if (payloadNode.has("id")) 
        {
            userId = payloadNode.get("id").asLong();
        }

        String username = payloadNode.has("sub") ? payloadNode.get("sub").asText() : String.valueOf(userId);

        //Extract role
        String role = null;
        if (payloadNode.has("role")) 
        {
            role = payloadNode.get("role").asText();
        } 
        else if (payloadNode.has("roles")) 
        {
            JsonNode rolesNode = payloadNode.get("roles");
            role = rolesNode.isArray() && !rolesNode.isEmpty() ? rolesNode.get(0).asText() : rolesNode.asText();
        }

        if (role == null || role.isBlank()) 
        {
            throw new UnauthorizedException("JWT does not contain a valid role claim");
        }

        if (role.startsWith("ROLE_")) 
        {
            role = role.substring(5);
        }

        return new UserPrincipal(userId, username, role.toUpperCase());
    }

    public boolean validateToken(String token) 
    {
        try 
        {
            validateAndExtract(token);
            return true;
        } 
        catch (Exception e) 
        {
            return false;
        }
    }

    public Long extractUserId(String token) 
    {
        return validateAndExtract(token).getUserId();
    }

    public String extractRole(String token) 
    {
        return validateAndExtract(token).getRole();
    }

    private byte[] decodeSecret(String secret) 
    {
        try 
        {
            return Base64.getDecoder().decode(secret);
        } 
        catch (IllegalArgumentException ex) 
        {
            return secret.getBytes(StandardCharsets.UTF_8);
        }
    }

    private void writeUnauthorizedResponse(HttpServletResponse response, String message) throws IOException 
    {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}");
    }
}

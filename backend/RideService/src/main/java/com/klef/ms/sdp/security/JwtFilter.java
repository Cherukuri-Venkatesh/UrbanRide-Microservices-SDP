package com.klef.ms.sdp.security;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter 
{
    private final JwtTokenValidator jwtTokenValidator;

    public JwtFilter(JwtTokenValidator jwtTokenValidator) 
    {
        this.jwtTokenValidator = jwtTokenValidator;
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
            writeUnauthorizedResponse(response, "Invalid authorization header format");
            return;
        }

        String token = authorizationHeader.substring(7).trim();
        if (token.isEmpty()) 
        {
            writeUnauthorizedResponse(response, "Token is empty");
            return;
        }

        try 
        {
            if (jwtTokenValidator.validateToken(token)) 
            {
                Long userId = jwtTokenValidator.extractUserId(token);
                String role = jwtTokenValidator.extractRole(token);
                String username = jwtTokenValidator.extractUsername(token);

                if (role != null) 
                {
                    UserPrincipal principal = new UserPrincipal(userId, username, role);
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } 
            else 
            {
                SecurityContextHolder.clearContext();
                writeUnauthorizedResponse(response, "Invalid or expired token");
                return;
            }

            filterChain.doFilter(request, response);
        } 
        catch (Exception ex) 
        {
            SecurityContextHolder.clearContext();
            writeUnauthorizedResponse(response, "Invalid or expired token: " + ex.getMessage());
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

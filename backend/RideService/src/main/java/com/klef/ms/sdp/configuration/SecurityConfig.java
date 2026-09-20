package com.klef.ms.sdp.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.klef.ms.sdp.security.JwtFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig 
{
    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) 
    {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception 
    {
        http.csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(httpBasic -> httpBasic.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/actuator/**", "/error", "/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()

                        // POST /ride: PASSENGER only
                        .requestMatchers(HttpMethod.POST, "/ride").hasRole("PASSENGER")

                        // GET /ride: ADMIN only
                        .requestMatchers(HttpMethod.GET, "/ride").hasRole("ADMIN")

                        // GET /ride/passenger/**: PASSENGER or ADMIN
                        .requestMatchers(HttpMethod.GET, "/ride/passenger/**").hasAnyRole("PASSENGER", "ADMIN")

                        // PUT /ride/*/driver: ADMIN only
                        .requestMatchers(HttpMethod.PUT, "/ride/*/driver").hasRole("ADMIN")

                        // PUT /ride/*/status: DRIVER or ADMIN
                        .requestMatchers(HttpMethod.PUT, "/ride/*/status").hasAnyRole("DRIVER", "ADMIN")

                        // PUT /ride/*/complete: DRIVER or ADMIN
                        .requestMatchers(HttpMethod.PUT, "/ride/*/complete").hasAnyRole("DRIVER", "ADMIN")

                        // PUT /ride/*/cancel: PASSENGER, DRIVER, or ADMIN
                        .requestMatchers(HttpMethod.PUT, "/ride/*/cancel").hasAnyRole("PASSENGER", "DRIVER", "ADMIN")

                        // GET /ride/*: PASSENGER, DRIVER, or ADMIN (ownership verified in Service)
                        .requestMatchers(HttpMethod.GET, "/ride/*").hasAnyRole("PASSENGER", "DRIVER", "ADMIN")

                        // Any other request must be authenticated
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write("{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Authentication is required to access this resource\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write("{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Access is denied: insufficient role or privileges\"}");
                        })
                );

        return http.build();
    }
}

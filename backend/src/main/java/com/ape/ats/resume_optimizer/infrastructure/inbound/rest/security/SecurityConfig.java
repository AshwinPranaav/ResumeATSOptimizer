package com.ape.ats.resume_optimizer.infrastructure.inbound.rest.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthFilter;
    private final RateLimiterFilter rateLimiterFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter, RateLimiterFilter rateLimiterFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.rateLimiterFilter = rateLimiterFilter;
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
        // 1. Disable CSRF (Cross-Site Request Forgery). Safe to disable because we use stateless JWTs, not session cookies.
                .csrf(AbstractHttpConfigurer::disable)
        // 2. Configure Route Permissions
                .authorizeHttpRequests(auth -> auth
                        // allow login/registration endpoints
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        // All ATS optimization endpoints strictly require a valid JWT
                        .requestMatchers("/api/v1/ats/**").authenticated()
                        .anyRequest().authenticated()
                )

        // 3. Make the session STATELESS (Crucial for SaaS scalability)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

        // 4. Inject our custom JWT filter BEFORE the standard Spring authentication filter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
        
        // 5. We need to run the RateLimiter Filter AFTER the custom JwtAuthenticationFilter
                .addFilterAfter(rateLimiterFilter, JwtAuthenticationFilter.class);
        return http.build();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

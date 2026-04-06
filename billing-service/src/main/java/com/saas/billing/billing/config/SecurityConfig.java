package com.saas.billing.billing.config;

import com.saas.billing.shared.security.BaseSecurityConfig;
import com.saas.billing.shared.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig extends BaseSecurityConfig {

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, ObjectMapper objectMapper) {
        super(jwtAuthFilter, objectMapper);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return applyCommonSecurity(http)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/plans").permitAll()
                        .requestMatchers("/api/v1/usage/**").authenticated()
                        .anyRequest().authenticated()
                )
                .build();
    }
}
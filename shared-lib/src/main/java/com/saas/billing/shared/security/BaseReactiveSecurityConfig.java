package com.saas.billing.shared.security;

import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

public abstract class BaseReactiveSecurityConfig {

    // Subclasses call this to get a pre-configured builder
    // then add their own route rules and call .build()
    protected ServerHttpSecurity applyCommonConfig(ServerHttpSecurity http) {
        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
            .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
            .securityContextRepository(NoOpServerSecurityContextRepository.getInstance()) // stateless
            .authorizeExchange(exchanges -> exchanges
                    // Auth endpoints — public
                    .pathMatchers("/auth/**").permitAll()
                    // Actuator health — public
                    .pathMatchers("/actuator/health").permitAll()
                    // Error — must be permitted or Spring Boot 4 returns 401
                    .pathMatchers("/error").permitAll()
            );
    }
}
package com.saas.billing.gateway.config;

import com.saas.billing.gateway.filter.JwtAuthenticationFilter;
import com.saas.billing.shared.exception.ErrorResponse;
import com.saas.billing.shared.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

//    protected final JwtAuthenticationFilter jwtAuthenticationFilter;
//    protected final ObjectMapper objectMapper;

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        .anyExchange().permitAll()  // ← permit all here
                )
//                .authorizeExchange(exchanges -> exchanges
//                        // Public endpoints — JWT filter also skips these
//                        .pathMatchers("/auth/**").permitAll()
//                        .pathMatchers("/tenants/register").permitAll()
//                        .pathMatchers("/actuator/health").permitAll()
//                        // Everything else requires a valid session
//                        // (actual JWT validation is in JwtAuthenticationFilter)
//                        .anyExchange().authenticated()
//                )
//                .addFilterBefore(jwtAuthenticationFilter, SecurityWebFiltersOrder.AUTHENTICATION)
//                .exceptionHandling(ex -> ex
//                        .authenticationEntryPoint(unauthorizedEntryPoint())
//                        .accessDeniedHandler(accessDeniedHandler())
//                )
                .build();
    }


    // Returns 401 JSON when request has no valid auth
//    @Bean
//    public ServerAuthenticationEntryPoint unauthorizedEntryPoint() {
//        return (request, response, ex) -> {
//            ErrorResponse body = ErrorResponse.of(
//                    HttpStatus.UNAUTHORIZED.value(),
//                    "Unauthorized",
//                    "Authentication required — provide a valid Bearer token",
//                    request.getRequest().getURI().toString()
//            );
//            objectMapper.writeValue(response.getOutputStream(), body);
//            return body;
//        };
//    }
//
//    // Returns 403 JSON when user is authenticated but lacks permission
//    @Bean
//    public AccessDeniedHandler accessDeniedHandler() {
//        return (request, response, ex) -> {
//            response.setStatus(HttpStatus.FORBIDDEN.value());
//            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
//            ErrorResponse body = ErrorResponse.of(
//                    HttpStatus.FORBIDDEN.value(),
//                    "Forbidden",
//                    "You don't have permission to access this resource",
//                    request.getRequestURI()
//            );
//            objectMapper.writeValue(response.getOutputStream(), body);
//        };
//    }
}
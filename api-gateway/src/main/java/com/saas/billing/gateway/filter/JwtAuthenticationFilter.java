package com.saas.billing.gateway.filter;

import com.saas.billing.shared.security.JwtService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    // Headers we inject downstream — must strip client-supplied ones first (spoofing prevention)
    public static final String HEADER_TENANT_ID = "X-Tenant-Id";
    public static final String HEADER_USER_ID   = "X-User-Id";
    public static final String HEADER_USER_ROLE = "X-User-Role";

    // Routes that bypass JWT validation entirely
    private static final List<String> PUBLIC_PATHS = List.of(
            "/auth/login",
            "/auth/register",
            "/tenants/register",
            "/actuator/health",
            "/actuator/gateway"
    );

    private final JwtService jwtService;

    @Override
    public int getOrder() {
        // Run before rate limiter (order 1) and logging (order 2)
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    public Mono<Void> filter(@NotNull ServerWebExchange exchange, @NonNull GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        // ── 1. Strip spoofed trusted headers from incoming request ──
        ServerHttpRequest sanitised = exchange.getRequest().mutate()
                .headers(h -> {
                    h.remove(HEADER_TENANT_ID);
                    h.remove(HEADER_USER_ID);
                    h.remove(HEADER_USER_ROLE);
                })
                .build();
        ServerWebExchange cleanExchange = exchange.mutate().request(sanitised).build();

        // ── 2. Public paths — forward without JWT ──
        if (isPublicPath(path)) {
            return chain.filter(cleanExchange);
        }

        // ── 3. Extract Bearer token ──
        String authHeader = cleanExchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or malformed Authorization header for path: {}", path);
            cleanExchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return cleanExchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);

        // ── 4. Validate token and extract claims ──
        try {
            if (!jwtService.isTokenValid(token)) {
                log.warn("Invalid JWT for path: {}", path);
                cleanExchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return cleanExchange.getResponse().setComplete();
            }

            String userId   = jwtService.extractEmail(token);
            String tenantId = jwtService.extractTenantId(token).toString();
            String role     = jwtService.extractRole(token);
            // In JwtAuthenticationFilter, after building enriched request
            log.debug("Forwarding to downstream — headers injected: X-Tenant-Id={}, X-User-Id={}, X-User-Role={}, Authorization={}",
                    tenantId,
                    userId,
                    role,
                    "Bearer " + token.substring(0, Math.min(token.length(), 20)) + "...");  // truncated for safety

            // ── 5. Forward trusted headers downstream ──
            ServerHttpRequest enriched = cleanExchange.getRequest().mutate()
                    .header(HEADER_TENANT_ID, tenantId)
                    .header(HEADER_USER_ID, userId)
                    .header(HEADER_USER_ROLE, role)
                    .build();

            log.debug("JWT validated — tenantId={}, userId={}, role={}, path={}", tenantId, userId, role, path);

            return chain.filter(cleanExchange.mutate().request(enriched).build());

        } catch (Exception e) {
            log.warn("JWT validation error for path {}: {}", path, e.getMessage());
            cleanExchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return cleanExchange.getResponse().setComplete();
        }
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }
}
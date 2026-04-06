// api-gateway/src/main/java/com/saas/billing/gateway/ratelimit/TenantRateLimiterKeyResolver.java
package com.saas.billing.gateway.ratelimit;

import com.saas.billing.gateway.filter.JwtAuthenticationFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@Component("tenantRateLimiterKeyResolver")
public class TenantRateLimiterKeyResolver implements KeyResolver {

    @Override
    public Mono<String> resolve(ServerWebExchange exchange) {
        // X-Tenant-Id is injected by JwtAuthenticationFilter (which runs first)
        // For public paths (e.g. /auth/**) the header won't exist — fall back to IP
        String tenantId = exchange.getRequest()
                .getHeaders()
                .getFirst(JwtAuthenticationFilter.HEADER_TENANT_ID);

        if (tenantId != null && !tenantId.isBlank()) {
            log.debug("Rate limit key: tenant={}", tenantId);
            return Mono.just("tenant:" + tenantId);
        }

        // Fallback for unauthenticated requests (public routes)
        String ip = exchange.getRequest().getRemoteAddress() != null
                ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                : "unknown";

        log.debug("Rate limit key: ip={}", ip);
        return Mono.just("ip:" + ip);
    }
}
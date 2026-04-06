package com.saas.billing.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1; // After JWT filter (HIGHEST_PRECEDENCE) and rate limiter (1)
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startMs = System.currentTimeMillis();

        String method   = exchange.getRequest().getMethod().name();
        String path     = exchange.getRequest().getURI().getPath();
        String tenantId = exchange.getRequest().getHeaders()
                .getFirst(JwtAuthenticationFilter.HEADER_TENANT_ID);

        log.info("→ {} {} [tenant={}]", method, path, tenantId != null ? tenantId : "anonymous");

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            ServerHttpResponse response = exchange.getResponse();
            long latency = System.currentTimeMillis() - startMs;

            log.info("← {} {} [tenant={}] status={} latency={}ms",
                    method, path,
                    tenantId != null ? tenantId : "anonymous",
                    response.getStatusCode(),
                    latency);
        }));
    }
}
package com.saas.billing.shared.autoconfigure;

import com.saas.billing.shared.exception.GlobalExceptionHandler;
import com.saas.billing.shared.security.JwtAuthFilter;
import com.saas.billing.shared.security.JwtService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Import;

//@AutoConfiguration
public class SharedLibAutoConfiguration {

    // JwtService is safe for both servlet and reactive — no servlet API dependency
    @AutoConfiguration
    @Import(JwtService.class)
    public static class JwtServiceConfig {}

    // Servlet-only beans — only loaded by tenant/billing/payment/notification services
    @AutoConfiguration
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @Import({JwtAuthFilter.class, GlobalExceptionHandler.class})
    public static class ServletSecurityConfig {}
}
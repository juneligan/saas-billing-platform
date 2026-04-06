package com.saas.billing.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.ReactiveUserDetailsServiceAutoConfiguration;

@SpringBootApplication(scanBasePackages = {
        "com.saas.billing.gateway",
        "com.saas.billing.shared"   // picks up JwtService from shared-lib
},
        exclude = {
                ReactiveUserDetailsServiceAutoConfiguration.class,  // stops the password generation
//                ReactiveSecurityAutoConfiguration.class             // we configure security ourselves
        })

public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
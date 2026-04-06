package com.saas.billing.billing;

import com.saas.billing.billing.config.PlanLimitProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {
        "com.saas.billing.billing",
        "com.saas.billing.shared"
})
@EnableScheduling
@EnableCaching
@EnableConfigurationProperties(PlanLimitProperties.class)
@EnableJpaRepositories(basePackages = "com.saas.billing.billing.repository")
public class BillingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(BillingServiceApplication.class, args);
    }
}

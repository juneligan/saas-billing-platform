package com.saas.billing.payment;

import com.saas.billing.payment.config.MockPaymentProperties;
import com.saas.billing.payment.config.OverageRateProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {
        "com.saas.billing.payment",
        "com.saas.billing.shared"
})
@EnableScheduling
@EnableConfigurationProperties({MockPaymentProperties.class, OverageRateProperties.class})
@EnableJpaRepositories(basePackages = "com.saas.billing.payment.repository")
public class PaymentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}

package com.saas.billing.payment.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter @Setter
@ConfigurationProperties(prefix = "payment.mock")
public class MockPaymentProperties {
    private double successRate = 0.80;
}
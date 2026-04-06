package com.saas.billing.payment.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import java.math.BigDecimal;

@Getter @Setter
@ConfigurationProperties(prefix = "payment.overage")
public class OverageRateProperties {
    private BigDecimal apiCallRate = new BigDecimal("0.001");
    private BigDecimal storageGbRate = new BigDecimal("0.50");
    private BigDecimal exportRate = new BigDecimal("0.05");
    private BigDecimal activeUsersRate = new BigDecimal("2.00");
}
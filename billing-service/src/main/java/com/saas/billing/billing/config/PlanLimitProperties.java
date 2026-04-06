package com.saas.billing.billing.config;

import com.saas.billing.billing.domain.FeatureType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@Getter @Setter
@ConfigurationProperties(prefix = "plan.limits")
public class PlanLimitProperties {
    private Map<String, Map<String, Long>> tiers;

    public long getLimit(String planName, FeatureType feature) {
        if (tiers == null) return Long.MAX_VALUE;
        Map<String, Long> tierLimits = tiers.get(planName.toUpperCase());
        if (tierLimits == null) return Long.MAX_VALUE;
        return tierLimits.getOrDefault(feature.name(), Long.MAX_VALUE);
    }
}
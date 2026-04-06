package com.saas.billing.payment.service;

import com.saas.billing.payment.config.OverageRateProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OverageCalculator {

    private final OverageRateProperties rates;

    // planLimits: feature -> limit, currentUsage: feature -> used
    public BigDecimal calculate(Map<String, Long> currentUsage, Map<String, Long> planLimits) {
        BigDecimal overage = BigDecimal.ZERO;

        overage = overage.add(calculateFeature(
                currentUsage.getOrDefault("API_CALL", 0L),
                planLimits.getOrDefault("API_CALL", Long.MAX_VALUE),
                rates.getApiCallRate()));

        overage = overage.add(calculateFeature(
                currentUsage.getOrDefault("STORAGE_GB", 0L),
                planLimits.getOrDefault("STORAGE_GB", Long.MAX_VALUE),
                rates.getStorageGbRate()));

        overage = overage.add(calculateFeature(
                currentUsage.getOrDefault("EXPORT", 0L),
                planLimits.getOrDefault("EXPORT", Long.MAX_VALUE),
                rates.getExportRate()));

        overage = overage.add(calculateFeature(
                currentUsage.getOrDefault("ACTIVE_USERS", 0L),
                planLimits.getOrDefault("ACTIVE_USERS", Long.MAX_VALUE),
                rates.getActiveUsersRate()));

        return overage;
    }

    private BigDecimal calculateFeature(long used, long limit, BigDecimal rate) {
        if (limit == Long.MAX_VALUE || used <= limit) return BigDecimal.ZERO;
        long overage = used - limit;
        return rate.multiply(BigDecimal.valueOf(overage));
    }
}
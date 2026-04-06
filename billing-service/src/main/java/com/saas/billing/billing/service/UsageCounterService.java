package com.saas.billing.billing.service;

import com.saas.billing.billing.domain.FeatureType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UsageCounterService {

    private final StringRedisTemplate stringRedisTemplate;
    private static final DateTimeFormatter PERIOD_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    private String buildKey(UUID tenantId, FeatureType feature, String period) {
        return "usage:" + tenantId + ":" + feature.name() + ":" + period;
    }

    public long increment(UUID tenantId, FeatureType feature, int quantity) {
        String period = LocalDate.now().format(PERIOD_FORMAT);
        String key = buildKey(tenantId, feature, period);
        Long result = stringRedisTemplate.opsForValue().increment(key, quantity);
        // TTL: keep for 2 months to survive month boundaries during daily sync
        stringRedisTemplate.expire(key, 60, TimeUnit.DAYS);
        return result != null ? result : 0L;
    }

    public long getCount(UUID tenantId, FeatureType feature, String period) {
        String key = buildKey(tenantId, feature, period);
        String val = stringRedisTemplate.opsForValue().get(key);
        return val != null ? Long.parseLong(val) : 0L;
    }

    public String currentPeriod() {
        return LocalDate.now().format(PERIOD_FORMAT);
    }
}
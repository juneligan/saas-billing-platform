package com.saas.billing.billing.service;

import com.saas.billing.billing.config.PlanLimitProperties;
import com.saas.billing.billing.domain.FeatureType;
import com.saas.billing.billing.domain.UsageEvent;
import com.saas.billing.billing.domain.UsageRecord;
import com.saas.billing.billing.dto.UsageResponse;
import com.saas.billing.billing.event.UsageRecordedEvent;
import com.saas.billing.billing.repository.UsageEventRepository;
import com.saas.billing.billing.repository.UsageRecordRepository;
import com.saas.billing.billing.repository.SubscriptionRepository;
import com.saas.billing.billing.domain.Subscription;
import com.saas.billing.shared.exception.ResourceNotFoundException;
import com.saas.billing.shared.exception.SubscriptionNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsageService {

    private final UsageCounterService counterService;
    private final UsageEventRepository usageEventRepository;
    private final UsageRecordRepository usageRecordRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PlanLimitProperties planLimitProperties;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public UsageResponse recordUsage(UUID tenantId, FeatureType feature, int quantity) {
        Subscription subscription = subscriptionRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found for tenant: " + tenantId));

        String planName = subscription.getPlan().getName();

        long currentCount = counterService.getCount(tenantId, feature, counterService.currentPeriod());
        long limit = planLimitProperties.getLimit(planName, feature);

        if (currentCount + quantity > limit) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Plan limit exceeded for feature " + feature + ". Limit: " + limit + ", Current: " + currentCount);
        }

        // 3. Increment Redis counter
        long newTotal = counterService.increment(tenantId, feature, quantity);

        // 4. Persist UsageEvent
        UsageEvent event = UsageEvent.builder()
                .tenantId(tenantId)
                .feature(feature)
                .quantity(quantity)
                .recordedAt(LocalDateTime.now())
                .build();
        usageEventRepository.save(event);

        // 5. Publish Kafka event
        UsageRecordedEvent kafkaEvent = UsageRecordedEvent.builder()
                .tenantId(tenantId)
                .feature(feature)
                .quantity(quantity)
                .newTotal(newTotal)
                .period(counterService.currentPeriod())
                .recordedAt(Instant.now())
                .build();
        kafkaTemplate.send("usage.recorded", tenantId.toString(), kafkaEvent);
        log.info("Usage recorded — tenant={} feature={} qty={} newTotal={}", tenantId, feature, quantity, newTotal);

        return UsageResponse.builder()
                .tenantId(tenantId.toString())
                .feature(feature)
                .quantityRecorded(quantity)
                .newTotal(newTotal)
                .limit(limit)
                .period(counterService.currentPeriod())
                .build();
    }

    public CurrentUsageResponse getCurrentUsage(UUID tenantId) {
        String period = counterService.currentPeriod();
        Subscription subscription = subscriptionRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new SubscriptionNotFoundException(tenantId));
        String planName = subscription.getPlan().getName();

        List<FeatureUsage> featureUsages = List.of(FeatureType.values()).stream()
                .map(f -> new FeatureUsage(
                        f,
                        counterService.getCount(tenantId, f, period),
                        planLimitProperties.getLimit(planName, f)
                ))
                .toList();

        return new CurrentUsageResponse(tenantId, period, planName, featureUsages);
    }

    public List<UsageRecord> getUsageHistory(UUID tenantId) {
        return usageRecordRepository.findByTenantIdOrderByPeriodDesc(tenantId);
    }

    // Inner response records — or move to a dto package
    public record FeatureUsage(FeatureType feature, long used, long limit) {}
    public record CurrentUsageResponse(UUID tenantId, String period, String plan, List<FeatureUsage> features) {}
}
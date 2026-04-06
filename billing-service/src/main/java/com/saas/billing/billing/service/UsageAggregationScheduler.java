package com.saas.billing.billing.service;

import com.saas.billing.billing.domain.FeatureType;
import com.saas.billing.billing.domain.UsageRecord;
import com.saas.billing.billing.repository.UsageRecordRepository;
import com.saas.billing.billing.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class UsageAggregationScheduler {

    private final UsageCounterService counterService;
    private final UsageRecordRepository usageRecordRepository;
    private final SubscriptionRepository subscriptionRepository;

    // Runs daily at 01:00 AM
    @Scheduled(cron = "0 0 1 * * *")
    public void flushRedisCountersToPostgres() {
        log.info("UsageAggregationScheduler — starting daily flush");
        String period = counterService.currentPeriod();

        // Get all distinct tenants with active subscriptions
        subscriptionRepository.findAll().forEach(subscription -> {
            UUID tenantId = subscription.getTenantId();
            for (FeatureType feature : FeatureType.values()) {
                long count = counterService.getCount(tenantId, feature, period);
                if (count == 0) continue;

                UsageRecord record = usageRecordRepository
                        .findByTenantIdAndFeatureAndPeriod(tenantId, feature, period)
                        .orElseGet(() -> UsageRecord.builder()
                                .tenantId(tenantId)
                                .feature(feature)
                                .period(period)
                                .totalUsage(0L)
                                .build());

                record.setTotalUsage(count);
                record.setLastSynced(LocalDateTime.now());
                usageRecordRepository.save(record);
            }
            log.info("Flushed usage for tenant={} period={}", tenantId, period);
        });

        log.info("UsageAggregationScheduler — flush complete");
    }
}
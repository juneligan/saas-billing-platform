package com.saas.billing.billing.service;

import com.saas.billing.billing.domain.SubscriptionStatus;
import com.saas.billing.billing.domain.Trial;
import com.saas.billing.billing.event.TrialExpiredEvent;
import com.saas.billing.billing.repository.SubscriptionRepository;
import com.saas.billing.billing.repository.TrialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrialExpiryScheduler {

    private final TrialRepository        trialRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Runs every hour — checks for trials that ended but haven't been notified
    @Scheduled(fixedRateString = "PT1H")      // production — every hour
//    @Scheduled(fixedDelayString = "PT10S")    // testing — every 10 seconds
    @Transactional
    public void processExpiredTrials() {
        List<Trial> expired = trialRepository.findExpiredUnnotified(Instant.now());

        if (expired.isEmpty()) {
            log.debug("No expired trials to process");
            return;
        }

        log.info("Processing {} expired trial(s)", expired.size());

        for (Trial trial : expired) {
            try {
                // Update subscription status to EXPIRED
                subscriptionRepository.findByTenantId(trial.getTenantId())
                        .ifPresent(sub -> {
                            if (sub.getStatus() == SubscriptionStatus.TRIALING) {
                                sub.setStatus(SubscriptionStatus.EXPIRED);
                                subscriptionRepository.save(sub);
                                log.info("Subscription expired for tenant {}",
                                        trial.getTenantId());
                            }
                        });

                // Fire Kafka event
                TrialExpiredEvent event = TrialExpiredEvent.of(trial.getTenantId());
                kafkaTemplate.send("trial.expired",
                        trial.getTenantId().toString(), event);

                // Mark notified so we don't fire again
                trial.setExpiredNotified(true);
                trialRepository.save(trial);

                log.info("Fired trial.expired event for tenant {}", trial.getTenantId());

            } catch (Exception e) {
                log.error("Failed to process expired trial for tenant {}: {}",
                        trial.getTenantId(), e.getMessage(), e);
                // Continue processing other tenants — don't let one failure stop the rest
            }
        }
    }
}
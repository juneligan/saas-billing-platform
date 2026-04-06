package com.saas.billing.billing.service;

import com.saas.billing.billing.domain.*;
import com.saas.billing.billing.dto.*;
import com.saas.billing.billing.repository.*;
import com.saas.billing.shared.exception.DuplicateResourceException;
import com.saas.billing.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final TrialRepository        trialRepository;
    private final PlanService            planService;

    // Called when a new tenant registers — starts FREE plan + 14 day trial
    @Transactional
    public SubscriptionResponse startTrial(UUID tenantId) {
        if (subscriptionRepository.findByTenantId(tenantId).isPresent())
            throw new DuplicateResourceException("Tenant already has a subscription");

        Plan freePlan = planService.getPlanByName("FREE");
        Instant now   = Instant.now();
        Instant end   = now.plus(14, ChronoUnit.DAYS);

        // Create trial record
        Trial trial = Trial.builder()
                .tenantId(tenantId)
                .startsAt(now)
                .endsAt(end)
                .build();
        trialRepository.save(trial);

        // Create subscription in TRIALING status
        Subscription sub = Subscription.builder()
                .tenantId(tenantId)
                .plan(freePlan)
                .status(SubscriptionStatus.TRIALING)
                .currentPeriodStart(now)
                .currentPeriodEnd(end)
                .build();
        sub = subscriptionRepository.save(sub);

        log.info("Trial started for tenant {} — expires {}", tenantId, end);
        return toResponse(sub);
    }

    // Upgrade or downgrade to a different plan
    @Transactional
    public SubscriptionResponse changePlan(UUID tenantId, String planName) {
        Subscription sub = subscriptionRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "No subscription found for tenant: " + tenantId));

        Plan newPlan  = planService.getPlanByName(planName);// updated this using ID
        Plan prevPlan = sub.getPlan();

        if (prevPlan.getId().equals(newPlan.getId()))
            throw new DuplicateResourceException("Tenant is already on plan: " + planName);

        sub.setPreviousPlan(prevPlan);
        sub.setPlan(newPlan);
        sub.setStatus(SubscriptionStatus.ACTIVE);
        sub.setCurrentPeriodStart(Instant.now());
        sub.setCurrentPeriodEnd(Instant.now().plus(30, ChronoUnit.DAYS));
        sub = subscriptionRepository.save(sub);

        log.info("Tenant {} changed plan: {} -> {}", tenantId,
                prevPlan.getName(), newPlan.getName());
        return toResponse(sub);
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(UUID tenantId) {
        Subscription sub = subscriptionRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "No subscription found for tenant: " + tenantId));
        return toResponse(sub);
    }

    @Transactional
    public SubscriptionResponse cancelSubscription(UUID tenantId) {
        Subscription sub = subscriptionRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "No subscription found for tenant: " + tenantId));
        sub.setStatus(SubscriptionStatus.CANCELLED);
        sub.setCancelledAt(Instant.now());
        sub = subscriptionRepository.save(sub);
        log.info("Subscription cancelled for tenant {}", tenantId);
        return toResponse(sub);
    }

    private SubscriptionResponse toResponse(Subscription sub) {
        return new SubscriptionResponse(
            sub.getId(), sub.getTenantId(),
            planService.toResponse(sub.getPlan()),
            Optional.ofNullable(sub.getPreviousPlan())
                    .map(o -> planService.toResponse(sub.getPreviousPlan()))
                    .orElse(null),
            sub.getStatus(),
            sub.getCurrentPeriodStart(),
            sub.getCurrentPeriodEnd(),
            sub.getStatus() == SubscriptionStatus.TRIALING
        );
    }
}
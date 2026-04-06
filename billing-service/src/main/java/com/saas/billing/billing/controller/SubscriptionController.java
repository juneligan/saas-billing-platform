package com.saas.billing.billing.controller;

import com.saas.billing.billing.dto.ChangePlanRequest;
import com.saas.billing.billing.dto.PlanResponse;
import com.saas.billing.billing.dto.SubscriptionResponse;
import com.saas.billing.billing.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Called right after tenant registration
    @PostMapping("/trial/{tenantId}")
    public ResponseEntity<SubscriptionResponse> startTrial(@PathVariable UUID tenantId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(subscriptionService.startTrial(tenantId));
    }

    @GetMapping("/{tenantId}")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(subscriptionService.getSubscription(tenantId));
    }

    @PutMapping("/{tenantId}/plan")
    public ResponseEntity<SubscriptionResponse> changePlan(
            @PathVariable UUID tenantId,
            @Valid @RequestBody ChangePlanRequest request) {
        SubscriptionResponse subscription = subscriptionService.changePlan(tenantId, request.planName());
        PlanResponse newPlan = subscription.plan();
        PlanResponse previousPlan = subscription.previousPlan();

        // After saving the updated subscription
        kafkaTemplate.send("subscription.changed", tenantId.toString(),
                Map.of(
                        "tenantId", tenantId.toString(),
                        "newPlan", newPlan.getName(),
                        "oldPlan", previousPlan.getName(),
                        "amount", newPlan.getMonthlyPrice()   // BigDecimal — your Plan entity field
                ));
        return ResponseEntity.ok(subscription);
    }

    @DeleteMapping("/{tenantId}")
    public ResponseEntity<SubscriptionResponse> cancel(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(subscriptionService.cancelSubscription(tenantId));
    }
}
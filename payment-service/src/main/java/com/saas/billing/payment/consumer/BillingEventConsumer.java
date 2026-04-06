package com.saas.billing.payment.consumer;

import com.saas.billing.payment.domain.ChargeTrigger;
import com.saas.billing.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class BillingEventConsumer {

    private final PaymentService paymentService;
    private final JsonMapper jsonMapper;

    @KafkaListener(topics = "trial.expired", groupId = "payment-service")
//    public void onTrialExpired(ConsumerRecord<String, Object> record) {
//        try {
//            log.info("PaymentService received trial.expired: {}", record.value());
//
//            if (!(record.value() instanceof Map<?, ?> rawMap)) {
//                log.warn("Unexpected type for trial.expired: {}",
//                        record.value().getClass());
//                return;
//            }
//
//            UUID tenantId = UUID.fromString(
//                    ((Map<String, Object>) rawMap).get("tenantId").toString());
//            log.info("Trial expired for tenant={} — awaiting plan selection", tenantId);
//
//        } catch (Exception e) {
//            log.error("Failed to process trial.expired event: {}", record.value(), e);
//        }
//    }
    public void onTrialExpired(Map<String, Object> event) {
        try {
//            Map<String, Object> event = jsonMapper.readValue(message, new TypeReference<>() {});
            log.info("PaymentService received trial.expired: {}", event);
            UUID tenantId = UUID.fromString(event.get("tenantId").toString());

            // FREE plan — no charge on trial expiry, just log
            // If tenant upgrades to paid plan, subscription.changed triggers the charge
            log.info("Trial expired for tenant={} — awaiting plan selection for charge", tenantId);

        } catch (Exception e) {
            log.error("Failed to process trial.expired message: {}", event, e);
        }
    }

    @KafkaListener(topics = "subscription.changed", groupId = "payment-service")
    public void onSubscriptionChanged(Map<String, Object> event) {
        try {
//            log.info("PaymentService received subscription.changed: {}", record.value());

//            Map<String, Object> event;
//
//            if (record.value() instanceof Map<?, ?> rawMap) {
//                event = (Map<String, Object>) rawMap;
//            } else {
//                log.warn("Unexpected type for subscription.changed: {}",
//                        record.value().getClass());
//                return;
//            }

            UUID tenantId = UUID.fromString(event.get("tenantId").toString());
            String newPlan = event.get("newPlan").toString();
            BigDecimal amount = new BigDecimal(event.get("amount").toString());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                log.info("Plan={} has no charge — skipping payment for tenant={}",
                        newPlan, tenantId);
                return;
            }

            paymentService.charge(tenantId, newPlan, amount,
                    ChargeTrigger.SUBSCRIPTION_UPGRADE, Map.of(), Map.of());

        } catch (Exception e) {
            log.error("Failed to process subscription.changed event: {}",
                    event, e);
            // Don't rethrow — prevents consumer from getting stuck on bad messages
        }
    }
//    public void onSubscriptionChanged(Map<String, Object> event) {
//        try {
////            Map<String, Object> event = jsonMapper.readValue(message, new TypeReference<>() {});
//            log.info("PaymentService received subscription.changed: {}", event);
//            UUID tenantId = UUID.fromString(event.get("tenantId").toString());
//            String newPlan = event.get("newPlan").toString();
//            BigDecimal amount = new BigDecimal(event.get("amount").toString());
//
//            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
//                log.info("Plan={} has no charge — skipping payment for tenant={}", newPlan, tenantId);
//                return;
//            }
//
//            paymentService.charge(tenantId, newPlan, amount,
//                    ChargeTrigger.SUBSCRIPTION_UPGRADE, Map.of(), Map.of());
//
//        } catch (Exception e) {
//            log.error("Failed to process trial.expired message: {}", event, e);
//        }
//    }
}
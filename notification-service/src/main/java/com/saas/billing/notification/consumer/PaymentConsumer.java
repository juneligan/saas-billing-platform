package com.saas.billing.notification.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentConsumer {

    private final JsonMapper jsonMapper;

    @KafkaListener(topics = "invoice.created", groupId = "notification-service")
    public void onInvoiceCreated(Map<String, Object> event) {
        log.info("[NOTIFICATION] Invoice created — tenant={} amount={} trigger={}",
            event.get("tenantId"), event.get("totalAmount"), event.get("triggerType"));
    }

    @KafkaListener(topics = "payment.succeeded", groupId = "notification-service")
    public void onPaymentSucceeded(Map<String, Object> event) {
        log.info("[NOTIFICATION] Payment succeeded — tenant={} amount={} ref={}",
                event.get("tenantId"), event.get("amount"), event.get("processorRef"));
    }

    @KafkaListener(topics = "payment.failed", groupId = "notification-service")
    public void onPaymentFailed(Map<String, Object> event) {
        try {

//            Map<String, Object> event = jsonMapper.readValue(message, new TypeReference<>() {});
            log.info("[NOTIFICATION] Payment FAILED — tenant={} amount={} reason={}",
                event.get("tenantId"), event.get("amount"), event.get("failureReason"));


        } catch (Exception e) {
            log.error("Failed to process trial.expired message: {}", event, e);
        }
    }

    @KafkaListener(topics = "payment.refunded", groupId = "notification-service")
    public void onPaymentRefunded(Map<String, Object> event) {
        try {

//            Map<String, Object> event = jsonMapper.readValue(message, new TypeReference<>() {});
            log.info("[NOTIFICATION] Payment refunded — tenant={} amount={}",
                event.get("tenantId"), event.get("amount"));


        } catch (Exception e) {
            log.error("Failed to process trial.expired message: {}", event, e);
        }
    }
}

package com.saas.billing.notification.consumer;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrialExpiredConsumer {

    private final JsonMapper jsonMapper;

    @KafkaListener(topics = "trial.expired", groupId = "notification-group")
    public void handleTrialExpired(Map<String, Object> event) {
        String tenantId  = (String) event.get("tenantId");
        String expiredAt = (String) event.get("expiredAt");

        log.info("Received trial.expired event — tenantId: {}, expiredAt: {}",
                tenantId, expiredAt);

        sendMockNotification(tenantId);
    }

    private void sendMockNotification(String tenantId) {
        log.info("""
            [MOCK NOTIFICATION]
            To:      tenant {}
            Subject: Your 14-day trial has expired
            Body:    Upgrade to PRO or ENTERPRISE to continue using the platform.
            """, tenantId);
    }
}
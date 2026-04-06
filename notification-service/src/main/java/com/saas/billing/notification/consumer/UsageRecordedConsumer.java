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
public class UsageRecordedConsumer {

    private final JsonMapper jsonMapper;

    @KafkaListener(topics = "usage.recorded", groupId = "notification-service")
    public void onUsageRecorded(Map<String, Object> event) {
        try {
//            Map<String, Object> event = jsonMapper.readValue(message, new TypeReference<>() {});
            log.info("[NOTIFICATION] Usage recorded event received: {}", event);
            // Phase 4: send alert if tenant is approaching plan limit

        } catch (Exception e) {
            log.error("Failed to process trial.expired message: {}", event, e);
        }
    }
}
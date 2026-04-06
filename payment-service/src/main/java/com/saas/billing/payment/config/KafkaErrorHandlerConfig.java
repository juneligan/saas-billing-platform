package com.saas.billing.payment.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.MessageListenerContainer;

@Slf4j
@Configuration
public class KafkaErrorHandlerConfig {

    @Bean
    public CommonErrorHandler kafkaErrorHandler() {
        return new CommonErrorHandler() {
            @Override
            public boolean handleOne(Exception thrownException,
                                     ConsumerRecord<?, ?> record,
                                     Consumer<?, ?> consumer,
                                     MessageListenerContainer container) {
                log.error("Kafka deserialization error — skipping message " +
                    "topic={} partition={} offset={} error={}",
                    record.topic(),
                    record.partition(),
                    record.offset(),
                    thrownException.getMessage());
                return true; // true = message is handled, skip and continue
            }
        };
    }
}
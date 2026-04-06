package com.saas.billing.billing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public KafkaAdmin.NewTopics billingTopics() {
        return new KafkaAdmin.NewTopics(
                TopicBuilder.name("trial.expired")
                        .partitions(3)
                        .replicas(1)
                        .build(),
                TopicBuilder.name("subscription.changed")
                        .partitions(3)
                        .replicas(1)
                        .build(),
                TopicBuilder.name("usage.recorded")
                        .partitions(3)
                        .replicas(1)
                        .build()
        );
    }
}
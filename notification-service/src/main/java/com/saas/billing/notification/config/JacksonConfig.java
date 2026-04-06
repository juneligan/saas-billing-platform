package com.saas.billing.notification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class JacksonConfig {

    @Bean
    public JsonMapper jsonMapper() {
        return JsonMapper.builder()
                // ISO-8601 dates (no timestamps) — built in, no extra module needed
                .findAndAddModules()
                .build();
    }
}
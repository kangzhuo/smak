package com.smak.app.adapter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdapterConfig {

    @Bean
    public AiServiceAdapter aiServiceAdapter() {
        return new MockAiServiceAdapter();
    }
}

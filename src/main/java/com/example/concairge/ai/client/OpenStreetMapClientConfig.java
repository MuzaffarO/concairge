package com.example.concairge.ai.client;

import feign.Logger;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenStreetMapClientConfig {

    @Bean
    Logger.Level osmFeignLoggerLevel() {
        return Logger.Level.BASIC;
    }

    @Bean
    RequestInterceptor osmRequestInterceptor() {
        return requestTemplate -> {
            // OpenStreetMap requires a User-Agent header
            requestTemplate.header("User-Agent", "ConciAIrge/1.0 (contact@concairge.com)");
        };
    }
}

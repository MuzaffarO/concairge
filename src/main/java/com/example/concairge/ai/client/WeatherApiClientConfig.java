package com.example.concairge.ai.client;

import feign.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WeatherApiClientConfig {

    @Bean
    Logger.Level weatherFeignLoggerLevel() {
        return Logger.Level.BASIC;
    }
}

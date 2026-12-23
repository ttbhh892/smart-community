package com.example.SmartCommunity.config;

import com.zhipu.oapi.ClientV4;
import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@ConfigurationProperties(prefix = "ai")
@ConditionalOnProperty(name = "ai.api-key")
@Data
public class ZhipuAiConfig {
    private String apiKey;

    @Bean
    public ClientV4 getClientV4() {
        return new ClientV4.Builder(apiKey)
                .networkConfig(30, 60, 60, 60, TimeUnit.SECONDS)
                .build();
    }
}

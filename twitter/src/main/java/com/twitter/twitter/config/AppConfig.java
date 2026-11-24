package com.twitter.twitter.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@EnableConfigurationProperties(AppProperties.class)
public class AppConfig {

    @Bean
    public WebClient usersWebClient(AppProperties properties, WebClient.Builder builder) {
        return builder.baseUrl(properties.getUsersBaseUrl()).build();
    }
}

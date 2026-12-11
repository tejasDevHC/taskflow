package com.taskflow.task.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig
{
    @Bean
    public RestClient projectRestClient(RestClient.Builder builder)
    {
        return builder.baseUrl("http://localhost:8082").build();
    }
}
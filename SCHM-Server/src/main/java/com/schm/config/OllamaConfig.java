package com.schm.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OllamaConfig {

    @Value("${ollama.api-url}")
    private String apiUrl;

    @Value("${ollama.model}")
    private String model;

    public String getApiUrl() {
        return apiUrl;
    }

    public String getModel() {
        return model;
    }
}

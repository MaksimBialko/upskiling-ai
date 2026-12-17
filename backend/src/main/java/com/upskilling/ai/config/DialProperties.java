package com.upskilling.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("dial")
public record DialProperties(String baseUrl, String apiKey, String model) {

    public DialProperties {
        require("dial.base-url", baseUrl);
        require("dial.api-key (set the DIAL_API_KEY environment variable)", apiKey);
        require("dial.model", model);
    }

    // Spring leaves an unresolved ${...} placeholder as literal text, so it must be rejected explicitly.
    private static void require(String name, String value) {
        if (value == null || value.isBlank() || value.startsWith("${")) {
            throw new IllegalStateException("Missing required configuration: " + name);
        }
    }
}

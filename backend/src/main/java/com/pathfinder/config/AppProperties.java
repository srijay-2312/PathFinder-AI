package com.pathfinder.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String jwtSecret,
        long jwtExpirationMs,
        String corsAllowedOrigins,
        String frontendUrl,
        int completionThreshold,
        boolean devMode,
        Ai ai
) {
    public record Ai(String provider, String groqApiKey, String groqBaseUrl, String groqModel, int timeoutSeconds) {}
}

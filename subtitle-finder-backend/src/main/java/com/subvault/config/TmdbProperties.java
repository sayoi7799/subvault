package com.subvault.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tmdb")
public record TmdbProperties(
        String apiKey,
        String baseUrl,
        String imageBaseUrl,
        ProxyConfig proxy
) {
    public record ProxyConfig(String host, int port) {}
}

package com.subvault.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "opensubtitles")
public record OpenSubtitlesProperties(
        String apiKey,
        String baseUrl
) {}

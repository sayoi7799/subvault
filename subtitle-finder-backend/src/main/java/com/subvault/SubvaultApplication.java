package com.subvault;

import com.subvault.config.TmdbProperties;
import com.subvault.config.OpenSubtitlesProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({TmdbProperties.class, OpenSubtitlesProperties.class})
public class SubvaultApplication {
    public static void main(String[] args) {
        SpringApplication.run(SubvaultApplication.class, args);
    }
}

package com.claimora.app.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "claimora.cache")
@Getter
@Setter
public class CacheProperties {
    private Duration defaultTtl = Duration.ofMinutes(30);
    private Map<String, Duration> ttls = new HashMap<>();
}

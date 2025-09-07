package com.currency.config;

import com.currency.domain.enumeration.TimeFormatter;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Configuration
@ConfigurationProperties(prefix = "application-config.time")
public class DateTimePatternProperties {

    private Map<String, String> format = new HashMap<>();

    public void setFormat(Map<String, String> format) {
        this.format = format;
    }

    @PostConstruct
    public void init() {
        Map<String, String> patterns = this.format
            .entrySet()
            .stream()
            .collect(Collectors.toMap(
                entry -> entry.getKey().toLowerCase(),
                Map.Entry::getValue));
        Arrays.stream(TimeFormatter.values())
            .forEach(
                formatter -> formatter.core(
                    Optional.ofNullable(patterns.get(formatter.name().toLowerCase()))
                        .map(DateTimeFormatter::ofPattern)
                        .orElse(DateTimeFormatter.ofPattern(patterns.get(TimeFormatter.DATE.name().toLowerCase())))
            ));
    }

}

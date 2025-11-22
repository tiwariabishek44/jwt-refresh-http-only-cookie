package com.chemiki.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Data
@Configuration
@ConfigurationProperties(prefix = "app.jwt")
public class JwtConfig {

    private String secret;
    private long accessTokenExpiry = 900_000L;  // 15 min default
    private long refreshTokenExpiry = 604_800_000L; // 7 days default
}
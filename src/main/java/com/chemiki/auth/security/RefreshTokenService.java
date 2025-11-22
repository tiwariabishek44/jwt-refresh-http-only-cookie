package com.chemiki.auth.security;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String REFRESH_TOKEN_PREFIX = "refresh_token:";

    public String createRefreshToken(String username, long expiryMs) {
        String token = UUID.randomUUID().toString();
        String key = REFRESH_TOKEN_PREFIX + token;

        redisTemplate.opsForValue().set(
                key,
                username,
                expiryMs,
                TimeUnit.MILLISECONDS
        );
        return token;
    }

    public String validateAndGetUsername(String token) {
        String key = REFRESH_TOKEN_PREFIX + token;
        String username = (String) redisTemplate.opsForValue().get(key);

        if (username != null) {
            // optionally delete on use (single-use) or keep for sliding expiry
            return username;
        }
        return null;
    }

    public void revokeToken(String token) {
        String key = REFRESH_TOKEN_PREFIX + token;
        redisTemplate.delete(key);
    }

    public void revokeAllUserTokens(String username) {
        // In real prod we’d keep a set per user, but for now simple scan (dev only)
        // Later we upgrade to userId → set<tokens>
    }
}
package com.personal_finance.personal_finance.security;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.Duration;
import java.util.Date;

@Service
public class TokenBlacklistService {

    // RedisTemplate for String keys and String values (JWTs)
    private final RedisTemplate<String, String> redisTemplate;

    public TokenBlacklistService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Adds a token to the blacklist in Redis with its expiration.
     * The token will automatically be removed by Redis after its expiration.
     * @param token The JWT string to blacklist.
     * @param expiration The expiration date of the token.
     */
    public void blacklistToken(String token, Date expiration) {
        if (token != null && expiration != null) {
            Instant now = Instant.now();
            Instant expiryInstant = expiration.toInstant();

            // Only blacklist if the token is not already expired
            if (expiryInstant.isAfter(now)) {
                // Calculate time until expiration
                Duration durationUntilExpiration = Duration.between(now, expiryInstant);
                redisTemplate.opsForValue().set(token, "blacklisted", durationUntilExpiration);
                // "blacklisted" is just a dummy value, the key's presence is what matters
            }
        }
    }

    /**
     * Checks if a token is present in the blacklist in Redis.
     * Redis automatically handles removal of expired keys, so just checking for existence is enough.
     * @param token The JWT string to check.
     * @return true if the token is blacklisted and not expired, false otherwise.
     */
    public boolean isBlacklisted(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        // If the key exists in Redis, it means it's blacklisted and not yet expired.
        return redisTemplate.hasKey(token);
    }

    // The cleanup scheduler is no longer needed as Redis handles TTL automatically.
}
package com.ape.ats.resume_optimizer.infrastructure.inbound.rest.security;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

import java.util.List;

public class RateLimiterService {

    // Notice we inject the raw String template, NOT your custom JSON template
    private final StringRedisTemplate stringRedisTemplate;
    private final RedisScript<Long> rateLimitLuaScript;

    // Configurable limits: 5 requests per 1 minute (60,000 ms)
    private static final long WINDOW_SIZE_MS = 60_000;
    private static final long MAX_REQUESTS = 5;

    public RateLimiterService(StringRedisTemplate stringRedisTemplate, RedisScript<Long> rateLimitLuaScript) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.rateLimitLuaScript = rateLimitLuaScript;
    }
    
    public boolean isAllowed(String userId) {
        long currentTimestamp = System.currentTimeMillis();

        // Find the start of the current minute and previous minute
        long currentWindowStart = (currentTimestamp / WINDOW_SIZE_MS) * WINDOW_SIZE_MS;
        long previousWindowStart = currentWindowStart - WINDOW_SIZE_MS;

        // Namespaced keys prevent collisions with your cache:task keys
        String currentKey = "ratelimit:" + userId + ":" + currentWindowStart;
        String previousKey = "ratelimit:" + userId + ":" + previousWindowStart;

        // Calculate the weight (How much of the previous window overlaps into our rolling window?)
        long elapsedInCurrentWindow = currentTimestamp - currentWindowStart;
        double previousWindowWeight = 1.0 - ((double) elapsedInCurrentWindow / WINDOW_SIZE_MS);

        // Execute the Lua Script using pure Strings
        Long result = stringRedisTemplate.execute(
                rateLimitLuaScript,
                List.of(previousKey, currentKey),
                String.valueOf(MAX_REQUESTS),
                String.valueOf(previousWindowWeight),
                String.valueOf(WINDOW_SIZE_MS * 2)    // TTL
        );
        
        return result != null && result == 1L;
    }
}

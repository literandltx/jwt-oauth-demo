package com.literandltx.jwtoauthdemo.config;

import java.time.Clock;

import com.literandltx.jwtoauthdemo.ratelimit.InMemoryRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class RateLimitConfig {

    @Bean
    public InMemoryRateLimiter rateLimiter() {
        return new InMemoryRateLimiter(Clock.systemUTC());
    }

    @Scheduled(fixedDelay = 60_000)
    public void evictExpiredWindows() {
        rateLimiter().evictExpired();
    }

}

package com.literandltx.jwtoauthdemo.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Fixed window counter with local state. */
public class InMemoryRateLimiter {

    public enum Type {
        IP("rate:ip:", 100, Duration.ofSeconds(60)),
        USER("rate:user:", 300, Duration.ofSeconds(60)),
        BURST("rate:burst:", 10, Duration.ofSeconds(10));

        private final String prefix;
        private final int limit;
        private final Duration window;

        Type(String prefix, int limit, Duration window) {
            this.prefix = prefix;
            this.limit = limit;
            this.window = window;
        }
    }

    public record Rejection(Type type, long retryAfterSeconds) {}

    private record Window(long resetAt, int count) {}

    private final Map<String, Window> windows = new HashMap<>();
    private final Clock clock;

    public InMemoryRateLimiter(Clock clock) {
        this.clock = clock;
    }

    public synchronized Optional<Rejection> tryAcquire(String ip, Long userId) {
        long now = clock.millis();
        List<Type> types = userId == null
                ? List.of(Type.IP, Type.BURST)
                : List.of(Type.IP, Type.USER, Type.BURST);

        Rejection rejection = null;
        for (Type type : types) {
            Window window = windows.get(key(type, ip, userId));
            if (window != null && now < window.resetAt() && window.count() >= type.limit) {
                long retryAfter = (window.resetAt() - now + 999) / 1000;
                if (rejection == null || retryAfter > rejection.retryAfterSeconds()) {
                    rejection = new Rejection(type, retryAfter);
                }
            }
        }
        if (rejection != null) {
            return Optional.of(rejection);
        }

        for (Type type : types) {
            windows.compute(key(type, ip, userId), (k, w) -> w == null || now >= w.resetAt()
                    ? new Window(now + type.window.toMillis(), 1)
                    : new Window(w.resetAt(), w.count() + 1));
        }
        return Optional.empty();
    }

    public synchronized void evictExpired() {
        long now = clock.millis();
        windows.values().removeIf(w -> now >= w.resetAt());
    }

    private String key(Type type, String ip, Long userId) {
        return type.prefix + (type == Type.USER ? userId : ip);
    }

}

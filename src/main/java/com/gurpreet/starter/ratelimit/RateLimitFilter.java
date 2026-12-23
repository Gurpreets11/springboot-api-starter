package com.gurpreet.starter.ratelimit;

import com.gurpreet.starter.autoconfigure.RateLimitProperties;
import com.gurpreet.starter.response.BaseResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bucket4j.*;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Bounded, local rate limiter. Forwarded headers must be resolved by trusted infrastructure. */
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {
    private final RateLimitProperties rateLimitProperties;
    private final ObjectMapper objectMapper;
    private final Map<String, Entry> buckets = new HashMap<>();
    private long lastCleanup = System.nanoTime();
    private record Entry(Bucket bucket, long lastSeen) {}

    private String path(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }
    private boolean matches(String path, String prefix) {
        return path.equals(prefix) || path.startsWith(prefix.endsWith("/") ? prefix : prefix + "/");
    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !rateLimitProperties.isEnabled() || rateLimitProperties.getExcludePaths()
                .stream().anyMatch(p -> matches(path(request), p));
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        boolean strict = rateLimitProperties.getStrictPaths().stream().anyMatch(p -> matches(path(request), p));
        long wait = consume(request.getRemoteAddr() + "|" + strict, strict);
        if (wait == 0) {
            chain.doFilter(request, response);
            return;
        }
        response.setStatus(429);
        response.setHeader("Retry-After", Long.toString(wait));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), BaseResponse.error("Too many requests - please try again shortly", 429));
    }
    // Serialize lookup, cleanup and consumption to avoid eviction races. Never hold the lock during downstream work.
    private synchronized long consume(String key, boolean strict) {
        long now = System.nanoTime();
        if (now - lastCleanup >= TimeUnit.SECONDS.toNanos(10)) {
            buckets.entrySet().removeIf(e -> now - e.getValue().lastSeen() >=
                    TimeUnit.SECONDS.toNanos(rateLimitProperties.getIdleTimeoutSeconds())
                    && e.getValue().bucket().getAvailableTokens() >= capacity(e.getKey().endsWith("|true")));
            lastCleanup = now;
        }
        Entry entry = buckets.get(key);
        if (entry == null) {
            if (buckets.size() >= rateLimitProperties.getMaxBuckets()) return 10;
            entry = new Entry(newBucket(strict), now);
        }
        buckets.put(key, new Entry(entry.bucket(), now));
        ConsumptionProbe probe = entry.bucket().tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) return 0;
        long nanos = probe.getNanosToWaitForRefill();
        return Math.max(1, nanos / 1_000_000_000L + (nanos % 1_000_000_000L == 0 ? 0 : 1));
    }
    private long capacity(boolean strict) {
        return strict ? rateLimitProperties.getStrictCapacity() : rateLimitProperties.getCapacity();
    }
    private Bucket newBucket(boolean strict) {
        long tokens = strict ? rateLimitProperties.getStrictRefillTokens() : rateLimitProperties.getRefillTokens();
        long seconds = strict ? rateLimitProperties.getStrictRefillDurationSeconds() : rateLimitProperties.getRefillDurationSeconds();
        return Bucket.builder().addLimit(Bandwidth.classic(capacity(strict),
                Refill.greedy(tokens, Duration.ofSeconds(seconds)))).build();
    }
}

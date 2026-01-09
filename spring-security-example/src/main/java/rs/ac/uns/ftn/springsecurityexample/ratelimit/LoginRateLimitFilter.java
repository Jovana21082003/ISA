package rs.ac.uns.ftn.springsecurityexample.ratelimit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final int CAPACITY = 5;                  // max tokena
    private static final double REFILL_TOKENS_PER_SEC = 5.0 / 60.0; // 5 tokena u minuti

    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(15))      // ne drži state večno
            .maximumSize(200_000)                           // zaštita od memory blow-up
            .build();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Ograničavamo samo login endpoint (prilagodi ako ti je druga ruta)
        return !("POST".equalsIgnoreCase(request.getMethod())
                && request.getRequestURI() != null
                && request.getRequestURI().startsWith("/auth/login"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String ip = getClientIp(request);
        Bucket bucket = buckets.get(ip, k -> new Bucket(CAPACITY, System.nanoTime()));

        boolean allowed;
        long retryAfterSeconds;

        synchronized (bucket) {
            bucket.refill();
            allowed = bucket.tryConsume();
            retryAfterSeconds = bucket.retryAfterSeconds();
        }

        if (!allowed) {
            response.setStatus(429);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
            response.getWriter().write("{\"message\":\"Too many login attempts. Try again later.\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private static class Bucket {
        private double tokens;
        private long lastRefillNanos;

        Bucket(double initialTokens, long nowNanos) {
            this.tokens = initialTokens;
            this.lastRefillNanos = nowNanos;
        }

        void refill() {
            long now = System.nanoTime();
            long elapsedNanos = now - lastRefillNanos;
            if (elapsedNanos <= 0) return;

            double elapsedSeconds = elapsedNanos / 1_000_000_000.0;
            double refill = elapsedSeconds * REFILL_TOKENS_PER_SEC;

            tokens = Math.min(CAPACITY, tokens + refill);
            lastRefillNanos = now;
        }

        boolean tryConsume() {
            if (tokens >= 1.0) {
                tokens -= 1.0;
                return true;
            }
            return false;
        }

        long retryAfterSeconds() {
            if (tokens >= 1.0) return 0;
            double missing = 1.0 - tokens;
            double seconds = missing / REFILL_TOKENS_PER_SEC;
            long s = (long) Math.ceil(seconds);
            return Math.max(1, s);
        }
    }
}

package rs.ac.uns.ftn.springsecurityexample.metrics;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ActiveUsers24hTracker {

    private final ConcurrentHashMap<String, Instant> lastSeen = new ConcurrentHashMap<>();
    private static final Duration WINDOW = Duration.ofHours(24);

    public ActiveUsers24hTracker(MeterRegistry registry) {
        Gauge.builder("app_active_users_24h", this, ActiveUsers24hTracker::countActiveLast24h)
                .description("Unique active users in the last 24 hours")
                .register(registry);
    }

    public void markActive(String userKey) {
        if (userKey != null && !userKey.isBlank()) {
            lastSeen.put(userKey, Instant.now());
        }
    }

    public double countActiveLast24h() {
        Instant cutoff = Instant.now().minus(WINDOW);
        // usput čistimo stare (opciono, ali korisno)
        lastSeen.entrySet().removeIf(e -> e.getValue().isBefore(cutoff));
        return lastSeen.size();
    }
}
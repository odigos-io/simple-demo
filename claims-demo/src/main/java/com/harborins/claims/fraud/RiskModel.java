package com.harborins.claims.fraud;

import com.harborins.claims.Scenario;
import com.harborins.claims.api.Models.LineItem;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The customer's risk features, built from their history and cached, and the score of a line item against them.
 * The scenario decides how the cache behaves (see {@link Scenario}).
 */
@Component
public class RiskModel {

    private static final long BUILD_NANOS = 160_000_000L;
    private static final long FULL_REBUILD_NANOS = 700_000_000L;
    private static final double TAIL_MISS_RATE = 0.05;

    private final Scenario scenario;
    private final Map<String, FeatureTable> cache = new ConcurrentHashMap<>();

    public RiskModel(Scenario scenario) {
        this.scenario = scenario;
    }

    public FeatureTable loadFeatures(String customerId) {
        return switch (scenario.current()) {
            // The lookup key carries the request time, so it never matches and every line item rebuilds the table.
            case HIDDEN_CPU -> {
                FeatureTable cached = cache.get(customerId + "@" + System.nanoTime());
                yield cached != null ? cached : FeatureTable.build(customerId, BUILD_NANOS);
            }
            // Mostly cached, but an eviction now and then rebuilds the full history.
            case TAIL_LATENCY -> ThreadLocalRandom.current().nextDouble() < TAIL_MISS_RATE
                    ? cache.compute(customerId, (key, old) -> FeatureTable.build(customerId, FULL_REBUILD_NANOS))
                    : cache.computeIfAbsent(customerId, key -> FeatureTable.build(customerId, BUILD_NANOS));
            case HEALTHY -> cache.computeIfAbsent(customerId, key -> FeatureTable.build(customerId, BUILD_NANOS));
        };
    }

    public double evaluate(FeatureTable features, LineItem item) {
        double weight = Math.log1p(item.amount()) / 10;
        return Math.min(1, features.mean() * weight);
    }

    /** Customers come and go; the cache doesn't need to keep them all. */
    @Scheduled(fixedDelay = 60_000)
    void trim() {
        if (cache.size() > 1_000) {
            cache.clear();
        }
    }
}

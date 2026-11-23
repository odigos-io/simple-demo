package com.harborins.claims.policy;

import org.springframework.stereotype.Component;

/** Policies by id, derived from the id so every id has one. */
@Component
public class PolicyStore {

    private static final String[] TIERS = {"basic", "plus", "premium"};
    private static final long LOOKUP_NANOS = 4_000_000L;

    public Policy find(String id) {
        int h = Math.abs(lookup(id));
        String tier = TIERS[h % TIERS.length];
        double limit = 2_000 + (h % 8) * 1_500;
        return new Policy(id, tier, limit, 100 + (h % 5) * 50);
    }

    private int lookup(String id) {
        long end = System.nanoTime() + LOOKUP_NANOS;
        int h = id.hashCode();
        while (System.nanoTime() < end) {
            h = 31 * h + Integer.rotateLeft(h, 7);
        }
        return id.hashCode() ^ (h & 0x7);
    }
}

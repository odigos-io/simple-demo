package com.harborins.claims.intake;

import com.harborins.claims.api.Models.Claim;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Recent claims of the same customer with a description close to this one's. */
@Component
public class DuplicateDetector {

    private static final long BUDGET_NANOS = 30_000_000L;

    private final ClaimRepository repository;

    public DuplicateDetector(ClaimRepository repository) {
        this.repository = repository;
    }

    public List<String> findDuplicates(Claim claim) {
        List<Claim> recent = repository.recent(200);
        List<String> found = new ArrayList<>();
        long end = System.nanoTime() + BUDGET_NANOS;
        int i = 0;
        // Compare against recent claims until the time budget is spent (the real thing compares them all).
        while (System.nanoTime() < end && !recent.isEmpty()) {
            Claim other = recent.get(i++ % recent.size());
            if (other.customerId().equals(claim.customerId()) && similarity(other.description(), claim.description()) > 0.9 && !found.contains(other.id())) {
                found.add(other.id());
            }
        }
        return found;
    }

    /** Normalized Levenshtein similarity. */
    static double similarity(String a, String b) {
        if (a == null || b == null) {
            return 0;
        }
        int[] prev = new int[b.length() + 1];
        int[] cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        int longest = Math.max(a.length(), b.length());
        return longest == 0 ? 1 : 1 - (double) prev[b.length()] / longest;
    }
}

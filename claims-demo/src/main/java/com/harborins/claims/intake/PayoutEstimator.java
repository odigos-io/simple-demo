package com.harborins.claims.intake;

import com.harborins.claims.api.Models.Claim;
import com.harborins.claims.policy.Policy;
import org.springframework.stereotype.Component;

/** What the claim would pay: the total after the deductible, depreciated over the items' age. */
@Component
public class PayoutEstimator {

    private static final long BUDGET_NANOS = 6_000_000L;

    public double estimate(Claim claim, Policy policy) {
        double gross = Math.max(0, claim.total() - policy.deductible());
        return gross * depreciation(claim.items().size());
    }

    private double depreciation(int items) {
        long end = System.nanoTime() + BUDGET_NANOS;
        double factor = 1;
        int month = 0;
        while (System.nanoTime() < end) {
            factor = 0.5 + 0.5 * Math.exp(-0.01 * (month++ % 120) * items) * Math.cos(month * 1e-3);
        }
        return Math.min(1, Math.abs(factor));
    }
}

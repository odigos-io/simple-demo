package com.harborins.claims.intake;

import com.harborins.claims.api.Models.Claim;
import com.harborins.claims.api.Models.LineItem;
import com.harborins.claims.policy.Policy;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/** The policy's coverage rules against each line item. */
@Component
public class CoverageRules {

    private static final Pattern EXCLUDED = Pattern.compile("(?i).*(cosmetic|wear and tear|pre-?existing).*");
    private static final long RULE_BUDGET_NANOS = 3_000_000L;

    public boolean check(Claim claim, Policy policy) {
        if (claim.total() > policy.coverageLimit()) {
            return false;
        }
        boolean covered = true;
        for (LineItem item : claim.items()) {
            covered &= matchesCoverage(item, policy);
        }
        return covered;
    }

    private boolean matchesCoverage(LineItem item, Policy policy) {
        long end = System.nanoTime() + RULE_BUDGET_NANOS / 3;
        boolean excluded = false;
        String text = item.description() == null ? item.sku() : item.description();
        while (System.nanoTime() < end) {
            excluded |= EXCLUDED.matcher(text + policy.tier()).matches();
        }
        return !excluded;
    }
}

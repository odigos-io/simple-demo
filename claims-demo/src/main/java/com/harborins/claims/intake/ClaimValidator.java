package com.harborins.claims.intake;

import com.harborins.claims.api.Models.Claim;
import com.harborins.claims.fraud.FraudScorer;
import com.harborins.claims.policy.Policy;
import org.springframework.stereotype.Component;

/** Whether a claim can be paid: covered by its policy and not likely fraud. */
@Component
public class ClaimValidator {

    public record Verdict(boolean accepted, double riskScore) {
    }

    private final CoverageRules coverage;
    private final FraudScorer fraud;

    public ClaimValidator(CoverageRules coverage, FraudScorer fraud) {
        this.coverage = coverage;
        this.fraud = fraud;
    }

    public Verdict validate(Claim claim, Policy policy) {
        boolean covered = coverage.check(claim, policy);
        double risk = fraud.score(claim);
        return new Verdict(covered && risk < 0.8, risk);
    }
}

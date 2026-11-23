package com.harborins.claims.intake;

import com.harborins.claims.api.Models.Claim;
import com.harborins.claims.api.Models.ClaimRequest;
import com.harborins.claims.api.Models.ClaimResult;
import com.harborins.claims.policy.Policy;
import com.harborins.claims.policy.PolicyClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/** Takes a claim in: its policy, validation (fraud included), duplicates, the payout, then stores and announces it. */
@Service
public class ClaimService {

    private final PolicyClient policies;
    private final ClaimValidator validator;
    private final DuplicateDetector duplicates;
    private final PayoutEstimator payouts;
    private final ClaimRepository repository;
    private final ClaimEvents events;

    public ClaimService(PolicyClient policies, ClaimValidator validator, DuplicateDetector duplicates, PayoutEstimator payouts,
                        ClaimRepository repository, ClaimEvents events) {
        this.policies = policies;
        this.validator = validator;
        this.duplicates = duplicates;
        this.payouts = payouts;
        this.repository = repository;
        this.events = events;
    }

    public ClaimResult process(ClaimRequest request) {
        Claim claim = new Claim("clm_" + UUID.randomUUID().toString().substring(0, 12), request.customerId(), request.policyId(),
                request.description(), request.items() == null ? List.of() : request.items(), System.currentTimeMillis());

        Policy policy = policies.fetchPolicy(claim.policyId());
        ClaimValidator.Verdict verdict = validator.validate(claim, policy);
        List<String> possibleDuplicates = duplicates.findDuplicates(claim);
        double payout = verdict.accepted() ? payouts.estimate(claim, policy) : 0;

        repository.save(claim);
        events.publish(claim, verdict);
        return new ClaimResult(claim.id(), verdict.accepted() ? "accepted" : "review", verdict.riskScore(), payout, possibleDuplicates);
    }
}

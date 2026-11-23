package com.harborins.claims.fraud;

import com.harborins.claims.api.Models.Claim;
import com.harborins.claims.intake.ClaimRepository;
import org.springframework.stereotype.Component;

/** Extra risk for customers who claim often. */
@Component
public class VelocityCheck {

    private final ClaimRepository repository;

    public VelocityCheck(ClaimRepository repository) {
        this.repository = repository;
    }

    public double check(String customerId) {
        long dayAgo = System.currentTimeMillis() - 86_400_000L;
        long recent = repository.search(customerId, 50).stream().filter(c -> c.createdAtMillis() > dayAgo).map(Claim::id).count();
        return Math.min(0.3, recent * 0.02);
    }
}

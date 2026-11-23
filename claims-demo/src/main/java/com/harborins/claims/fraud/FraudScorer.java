package com.harborins.claims.fraud;

import com.harborins.claims.api.Models.Claim;
import com.harborins.claims.api.Models.LineItem;
import org.springframework.stereotype.Component;

/** 0..1: how likely the claim is fraud, from the customer's risk features per line item and how often they claim. */
@Component
public class FraudScorer {

    private final RiskModel model;
    private final VelocityCheck velocity;

    public FraudScorer(RiskModel model, VelocityCheck velocity) {
        this.model = model;
        this.velocity = velocity;
    }

    public double score(Claim claim) {
        double risk = 0;
        for (LineItem item : claim.items()) {
            FeatureTable features = model.loadFeatures(claim.customerId());
            risk = Math.max(risk, model.evaluate(features, item));
        }
        return Math.min(1, risk + velocity.check(claim.customerId()));
    }
}

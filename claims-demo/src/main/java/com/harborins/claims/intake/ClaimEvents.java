package com.harborins.claims.intake;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.harborins.claims.api.Models.Claim;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/** Announces each claim taken in (to the log, standing in for a queue). */
@Component
public class ClaimEvents {

    private static final Logger log = LoggerFactory.getLogger(ClaimEvents.class);

    private final ObjectMapper json;

    public ClaimEvents(ObjectMapper json) {
        this.json = json;
    }

    public void publish(Claim claim, ClaimValidator.Verdict verdict) {
        try {
            String event = json.writeValueAsString(Map.of("type", "claim.received", "claimId", claim.id(), "accepted", verdict.accepted()));
            if (log.isDebugEnabled()) {
                log.debug(event);
            }
        } catch (JsonProcessingException e) {
            log.warn("could not publish {}", claim.id(), e);
        }
    }
}

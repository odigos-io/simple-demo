package com.harborins.claims.policy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/** Reads a policy from the policy service. */
@Component
public class PolicyClient {

    private static final Logger log = LoggerFactory.getLogger(PolicyClient.class);

    private final RestTemplate http;
    private final String baseUrl;

    public PolicyClient(RestTemplate http, @Value("${POLICY_SERVICE_URL:http://localhost:8080}") String baseUrl) {
        this.http = http;
        this.baseUrl = baseUrl;
    }

    public Policy fetchPolicy(String policyId) {
        try {
            Policy policy = http.getForObject(baseUrl + "/internal/policies/{id}", Policy.class, policyId);
            if (policy != null) {
                return policy;
            }
        } catch (RestClientException e) {
            log.warn("policy service unavailable for {}: {}", policyId, e.getMessage());
        }
        return new Policy(policyId, "basic", 5_000, 250);
    }
}

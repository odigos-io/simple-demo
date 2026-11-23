package com.harborins.claims.policy;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** The policy service's API (the same app, deployed as policy-service). */
@RestController
public class PolicyController {

    private final PolicyStore store;

    public PolicyController(PolicyStore store) {
        this.store = store;
    }

    @GetMapping("/internal/policies/{id}")
    public Policy get(@PathVariable String id) {
        return store.find(id);
    }
}

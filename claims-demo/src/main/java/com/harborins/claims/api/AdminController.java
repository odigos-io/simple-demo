package com.harborins.claims.api;

import com.harborins.claims.Scenario;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Switches the demo's scenario while it runs. */
@RestController
@RequestMapping("/admin/scenario")
public class AdminController {

    private final Scenario scenario;

    public AdminController(Scenario scenario) {
        this.scenario = scenario;
    }

    @GetMapping
    public Map<String, String> get() {
        return Map.of("scenario", scenario.current().label());
    }

    @PostMapping("/{name}")
    public Map<String, String> set(@PathVariable String name) {
        scenario.set(Scenario.Name.parse(name));
        return get();
    }
}

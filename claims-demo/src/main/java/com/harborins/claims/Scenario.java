package com.harborins.claims;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * What is wrong with the service right now. Set with SCENARIO at start, or live with POST /admin/scenario/{name}.
 * <ul>
 *   <li>hidden-cpu: the risk features are rebuilt on every line item (a cache key that never matches).</li>
 *   <li>tail-latency: the cache works, but about 1 in 20 lookups misses and rebuilds a large table.</li>
 *   <li>healthy: the cache works.</li>
 * </ul>
 */
@Component
public class Scenario {

    public enum Name {
        HEALTHY, HIDDEN_CPU, TAIL_LATENCY;

        public static Name parse(String value) {
            return Name.valueOf(value.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
        }

        public String label() {
            return name().toLowerCase(Locale.ROOT).replace('_', '-');
        }
    }

    private volatile Name current;

    public Scenario(@Value("${SCENARIO:hidden-cpu}") String initial) {
        this.current = Name.parse(initial);
    }

    public Name current() {
        return current;
    }

    public void set(Name name) {
        this.current = name;
    }
}

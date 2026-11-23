package com.harborins.claims.intake;

import com.harborins.claims.api.Models.Claim;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/** Claims in memory: by id, and the most recent ones. */
@Repository
public class ClaimRepository {

    private static final int KEEP = 5_000;

    private final Map<String, Claim> byId = new ConcurrentHashMap<>();
    private final Deque<Claim> latest = new ConcurrentLinkedDeque<>();

    public void save(Claim claim) {
        byId.put(claim.id(), claim);
        latest.addFirst(claim);
        while (latest.size() > KEEP) {
            Claim dropped = latest.pollLast();
            if (dropped != null) {
                byId.remove(dropped.id());
            }
        }
    }

    public Optional<Claim> find(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    public List<Claim> recent(int limit) {
        List<Claim> out = new ArrayList<>(limit);
        for (Claim claim : latest) {
            if (out.size() == limit) {
                break;
            }
            out.add(claim);
        }
        return out;
    }

    public List<Claim> search(String customerId, int limit) {
        List<Claim> out = new ArrayList<>(limit);
        for (Claim claim : latest) {
            if (out.size() == limit) {
                break;
            }
            if (customerId == null || claim.customerId().equals(customerId)) {
                out.add(claim);
            }
        }
        return out;
    }
}

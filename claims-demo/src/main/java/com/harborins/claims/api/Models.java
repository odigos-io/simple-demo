package com.harborins.claims.api;

import java.util.List;

public final class Models {
    private Models() {
    }

    public record LineItem(String sku, String description, double amount) {
    }

    public record ClaimRequest(String customerId, String policyId, String description, List<LineItem> items) {
    }

    public record Claim(String id, String customerId, String policyId, String description, List<LineItem> items, long createdAtMillis) {
        public double total() {
            return items.stream().mapToDouble(LineItem::amount).sum();
        }
    }

    public record ClaimResult(String id, String status, double riskScore, double payout, List<String> possibleDuplicates) {
    }

    public record DocumentResult(String claimId, int pages, String checksum, boolean readable) {
    }
}

package com.harborins.claims.fraud;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** A customer's risk features: one hashed row per past event, normalized (the last {@value #WINDOW} kept). */
public final class FeatureTable {

    private static final int WINDOW = 4_096;

    private final long[] rows;
    private final int size;

    private FeatureTable(long[] rows, int size) {
        this.rows = rows;
        this.size = size;
    }

    /** Hashes the customer's history row by row; the history is as long as the time it's given. */
    static FeatureTable build(String customerId, long budgetNanos) {
        long end = System.nanoTime() + budgetNanos;
        long[] rows = new long[WINDOW];
        int n = 0;
        MessageDigest digest = sha256();
        while (System.nanoTime() < end) {
            rows[n % WINDOW] = hashRow(digest, customerId, n);
            n++;
        }
        int size = Math.min(n, WINDOW);
        normalize(rows, size);
        return new FeatureTable(rows, size);
    }

    private static long hashRow(MessageDigest digest, String customerId, int row) {
        byte[] out = digest.digest((customerId + "#" + row).getBytes(StandardCharsets.UTF_8));
        long value = 0;
        for (int i = 0; i < 8; i++) {
            value = (value << 8) | (out[i] & 0xff);
        }
        return value;
    }

    private static void normalize(long[] rows, int n) {
        for (int i = 0; i < n; i++) {
            rows[i] = Math.abs(rows[i] % 1_000);
        }
    }

    double mean() {
        if (size == 0) {
            return 0;
        }
        long sum = 0;
        for (int i = 0; i < size; i++) {
            sum += rows[i];
        }
        return sum / (double) size / 1_000;
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

package com.harborins.claims.docs;

import com.harborins.claims.api.Models.DocumentResult;
import org.springframework.stereotype.Component;

import java.util.zip.CRC32;

/** Reads an uploaded document: pages, a checksum, and whether the text is readable. */
@Component
public class DocumentChecker {

    private static final long PAGE_NANOS = 25_000_000L;

    public DocumentResult ocrScan(String claimId, byte[] content) {
        int pages = 1 + content.length / 4_096 + Math.abs(claimId.hashCode() % 3);
        int readable = 0;
        for (int page = 0; page < pages; page++) {
            readable += recognizePage(content, page) ? 1 : 0;
        }
        return new DocumentResult(claimId, pages, checksum(content), readable == pages);
    }

    private boolean recognizePage(byte[] content, int page) {
        long end = System.nanoTime() + PAGE_NANOS;
        long acc = page;
        while (System.nanoTime() < end) {
            for (int i = 0; i < 64; i++) {
                acc = acc * 6364136223846793005L + (content.length == 0 ? i : content[(i + page) % content.length]);
            }
        }
        return acc != 42;
    }

    private String checksum(byte[] content) {
        CRC32 crc = new CRC32();
        crc.update(content);
        return Long.toHexString(crc.getValue());
    }
}

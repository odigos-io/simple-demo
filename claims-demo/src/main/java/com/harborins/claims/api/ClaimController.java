package com.harborins.claims.api;

import com.harborins.claims.api.Models.ClaimRequest;
import com.harborins.claims.api.Models.ClaimResult;
import com.harborins.claims.api.Models.DocumentResult;
import com.harborins.claims.docs.DocumentChecker;
import com.harborins.claims.intake.ClaimRepository;
import com.harborins.claims.intake.ClaimService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claims;
    private final ClaimRepository repository;
    private final DocumentChecker documents;

    public ClaimController(ClaimService claims, ClaimRepository repository, DocumentChecker documents) {
        this.claims = claims;
        this.repository = repository;
        this.documents = documents;
    }

    @PostMapping
    public ClaimResult submit(@RequestBody ClaimRequest request) {
        return claims.process(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Models.Claim> get(@PathVariable String id) {
        return repository.find(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<Models.Claim> search(@RequestParam(required = false) String customerId) {
        return repository.search(customerId, 20);
    }

    @PostMapping("/{id}/documents")
    public ResponseEntity<DocumentResult> attachDocument(@PathVariable String id, @RequestBody(required = false) byte[] content) {
        if (repository.find(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(documents.ocrScan(id, content == null ? new byte[0] : content));
    }
}

package dev.jotap86.claimstriage.web;

import dev.jotap86.claimstriage.model.ClaimAnalysis;
import dev.jotap86.claimstriage.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService service;

    public ClaimController(ClaimService service) {
        this.service = service;
    }

    @PostMapping("/analyze")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse analyze(@Valid @RequestBody AnalyzeRequest request) {
        ClaimAnalysis analisis = service.analyze(request.text());
        return ClaimResponse.from(analisis);
    }

    @GetMapping
    public List<ClaimResponse> list() {
        return service.findAll().stream().map(ClaimResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ClaimResponse get(@PathVariable Long id) {
        return ClaimResponse.from(service.findById(id));
    }
}

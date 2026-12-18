package dev.jotap86.claimstriage.service;

import dev.jotap86.claimstriage.llm.LlmClient;
import dev.jotap86.claimstriage.llm.LlmResult;
import dev.jotap86.claimstriage.model.ClaimAnalysis;
import dev.jotap86.claimstriage.repository.ClaimAnalysisRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClaimService {

    private final LlmClient llmClient;
    private final ClaimAnalysisRepository repository;

    public ClaimService(LlmClient llmClient, ClaimAnalysisRepository repository) {
        this.llmClient = llmClient;
        this.repository = repository;
    }

    // No uso @Transactional aquí a propósito: así no mantengo una transacción abierta
    // mientras espero la respuesta del modelo. El save() ya abre la suya.
    public ClaimAnalysis analyze(String claimText) {
        String texto = claimText.trim();
        LlmResult resultado = llmClient.analyze(texto);
        ClaimAnalysis analisis = new ClaimAnalysis(
                texto,
                resultado.category(),
                resultado.urgency(),
                resultado.summary(),
                resultado.suggestedReply(),
                llmClient.name());
        return repository.save(analisis);
    }

    public List<ClaimAnalysis> findAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public ClaimAnalysis findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ClaimNotFoundException(id));
    }
}

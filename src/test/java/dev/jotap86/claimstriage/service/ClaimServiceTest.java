package dev.jotap86.claimstriage.service;

import dev.jotap86.claimstriage.llm.LlmClient;
import dev.jotap86.claimstriage.llm.LlmResult;
import dev.jotap86.claimstriage.model.Category;
import dev.jotap86.claimstriage.model.ClaimAnalysis;
import dev.jotap86.claimstriage.model.Urgency;
import dev.jotap86.claimstriage.repository.ClaimAnalysisRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClaimServiceTest {

    private LlmClient llm;
    private ClaimAnalysisRepository repository;
    private ClaimService service;

    @BeforeEach
    void preparar() {
        llm = mock(LlmClient.class);
        repository = mock(ClaimAnalysisRepository.class);
        service = new ClaimService(llm, repository);
        when(llm.name()).thenReturn("falso");
        when(repository.save(any(ClaimAnalysis.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void guardaElResultadoDelModeloConElTextoLimpio() {
        when(llm.analyze("Me han robado")).thenReturn(
                new LlmResult(Category.ROBO, Urgency.MEDIA, "Robo", "Gracias por avisarnos"));

        ClaimAnalysis resultado = service.analyze("   Me han robado  ");

        ArgumentCaptor<ClaimAnalysis> captor = ArgumentCaptor.forClass(ClaimAnalysis.class);
        verify(repository).save(captor.capture());
        assertEquals("Me han robado", captor.getValue().getClaimText());
        assertEquals(Category.ROBO, resultado.getCategory());
        assertEquals("falso", resultado.getProvider());
    }

    @Test
    void siNoExisteElIdLanzaNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ClaimNotFoundException.class, () -> service.findById(99L));
    }
}

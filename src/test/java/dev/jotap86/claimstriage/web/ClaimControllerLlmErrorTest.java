package dev.jotap86.claimstriage.web;

import dev.jotap86.claimstriage.llm.LlmClient;
import dev.jotap86.claimstriage.llm.LlmException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "llm.provider=local")
@AutoConfigureMockMvc
class ClaimControllerLlmErrorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LlmClient llmClient;

    @Test
    void siFallaElModeloDevuelve502SinDetallesInternos() throws Exception {
        when(llmClient.analyze(anyString())).thenThrow(new LlmException("clave inválida: sk-secreto"));

        mockMvc.perform(post("/api/claims/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Hola\"}"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("No se ha podido analizar la reclamación. Inténtelo más tarde."));
    }

    @Test
    void siHayUnErrorInesperadoDevuelve500ConElFormatoDeError() throws Exception {
        when(llmClient.analyze(anyString())).thenThrow(new IllegalStateException("fallo interno: detalle privado"));

        mockMvc.perform(post("/api/claims/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Hola\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno. Inténtelo más tarde."))
                .andExpect(jsonPath("$.details").isArray());
    }
}

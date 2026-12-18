package dev.jotap86.claimstriage.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "llm.provider=local")
@AutoConfigureMockMvc
class ClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void analizaYDevuelve201() throws Exception {
        mockMvc.perform(post("/api/claims/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Ayer me robaron el coche\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.category").value("ROBO"))
                .andExpect(jsonPath("$.urgency").value("MEDIA"))
                .andExpect(jsonPath("$.provider").value("local"));
    }

    @Test
    void textoVacioDevuelve400() throws Exception {
        mockMvc.perform(post("/api/claims/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Datos no válidos"))
                .andExpect(jsonPath("$.details[0]").exists());
    }

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/claims/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("esto no es json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void idInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/claims/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void idNoNumericoDevuelve400ConElFormatoDeError() throws Exception {
        mockMvc.perform(get("/api/claims/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El parámetro 'id' no es válido"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void despuesDeAnalizarApareceEnElListado() throws Exception {
        mockMvc.perform(post("/api/claims/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Tengo humedad en la vivienda\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/claims"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.category == 'DANOS_HOGAR')]").isNotEmpty());
    }
}

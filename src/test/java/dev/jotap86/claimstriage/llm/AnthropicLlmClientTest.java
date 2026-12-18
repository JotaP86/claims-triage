package dev.jotap86.claimstriage.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jotap86.claimstriage.model.Category;
import dev.jotap86.claimstriage.model.Urgency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Estas pruebas no llaman a la API real: simulan la respuesta con MockRestServiceServer. */
class AnthropicLlmClientTest {

    private MockRestServiceServer server;
    private AnthropicLlmClient client;

    @BeforeEach
    void preparar() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new AnthropicLlmClient(builder, new ObjectMapper(),
                "https://api.anthropic.com", "clave-de-prueba", "modelo-de-prueba");
    }

    private String respuestaConTexto(String textoDelModelo) throws Exception {
        return new ObjectMapper().writeValueAsString(
                Map.of("content", List.of(Map.of("type", "text", "text", textoDelModelo))));
    }

    @Test
    void enviaLaPeticionConLaClaveYElModelo() throws Exception {
        String json = """
                {"categoria":"ROBO","urgencia":"MEDIA","resumen":"Robo de coche","respuesta_sugerida":"Necesitamos la denuncia."}
                """;
        server.expect(requestTo("https://api.anthropic.com/v1/messages"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer clave-de-prueba"))
                .andExpect(header("anthropic-version", "2026-10-21"))
                .andExpect(content().string(containsString("modelo-de-prueba")))
                .andRespond(withSuccess(respuestaConTexto(json), MediaType.APPLICATION_JSON));

        LlmResult r = client.analyze("Me han robado el coche");

        assertEquals(Category.ROBO, r.category());
        assertEquals(Urgency.MEDIA, r.urgency());
        assertEquals("Robo de coche", r.summary());
        server.verify();
    }

    @Test
    void aceptaElJsonDentroDeUnBloqueDeCodigo() throws Exception {
        String texto = "```json\n{\"categoria\":\"SALUD\",\"urgencia\":\"ALTA\","
                + "\"resumen\":\"Ingreso\",\"respuesta_sugerida\":\"Revisaremos su póliza.\"}\n```";
        server.expect(requestTo("https://api.anthropic.com/v1/messages"))
                .andRespond(withSuccess(respuestaConTexto(texto), MediaType.APPLICATION_JSON));

        LlmResult r = client.analyze("Estoy ingresado");

        assertEquals(Category.SALUD, r.category());
        assertEquals(Urgency.ALTA, r.urgency());
    }

    @Test
    void siLaCategoriaNoExisteLanzaLlmException() throws Exception {
        String json = "{\"categoria\":\"INVENTADA\",\"urgencia\":\"BAJA\",\"resumen\":\"x\",\"respuesta_sugerida\":\"y\"}";
        server.expect(requestTo("https://api.anthropic.com/v1/messages"))
                .andRespond(withSuccess(respuestaConTexto(json), MediaType.APPLICATION_JSON));

        assertThrows(LlmException.class, () -> client.analyze("texto"));
    }

    @Test
    void siElModeloNoDevuelveJsonLanzaLlmException() throws Exception {
        server.expect(requestTo("https://api.anthropic.com/v1/messages"))
                .andRespond(withSuccess(respuestaConTexto("Lo siento, no puedo ayudar con eso."),
                        MediaType.APPLICATION_JSON));

        assertThrows(LlmException.class, () -> client.analyze("texto"));
    }

    @Test
    void siLaApiFallaLanzaLlmException() {
        server.expect(requestTo("https://api.anthropic.com/v1/messages"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThrows(LlmException.class, () -> client.analyze("texto"));
    }

    @Test
    void sinClaveDeApiNoArranca() {
        assertThrows(IllegalStateException.class, () -> new AnthropicLlmClient(
                RestClient.builder(), new ObjectMapper(), "https://api.anthropic.com", "", "modelo"));
    }
}

package dev.jotap86.claimstriage.llm;

import dev.jotap86.claimstriage.model.Category;
import dev.jotap86.claimstriage.model.Urgency;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuleBasedLlmClientTest {

    private final RuleBasedLlmClient client = new RuleBasedLlmClient();

    @Test
    void detectaUnRobo() {
        LlmResult r = client.analyze("Ayer me robaron el coche de la puerta de casa");
        assertEquals(Category.ROBO, r.category());
        assertEquals(Urgency.MEDIA, r.urgency());
    }

    @Test
    void detectaUnAccidenteConHeridosComoUrgente() {
        LlmResult r = client.analyze("Choque en la autovía, hay un herido y ha venido la ambulancia");
        assertEquals(Category.ACCIDENTE_TRAFICO, r.category());
        assertEquals(Urgency.ALTA, r.urgency());
    }

    @Test
    void ignoraAcentosYMayusculas() {
        LlmResult r = client.analyze("HUMEDAD en la vivienda desde hace semanas");
        assertEquals(Category.DANOS_HOGAR, r.category());
    }

    @Test
    void sinPalabrasConocidasEsOtrosYBaja() {
        LlmResult r = client.analyze("Quiero cambiar mi dirección de correo");
        assertEquals(Category.OTROS, r.category());
        assertEquals(Urgency.BAJA, r.urgency());
    }

    @Test
    void elResumenNoSuperaLos200Caracteres() {
        LlmResult r = client.analyze("a ".repeat(500));
        assertTrue(r.summary().length() <= 200);
    }
}

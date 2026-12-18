package dev.jotap86.claimstriage.llm;

import dev.jotap86.claimstriage.model.Category;
import dev.jotap86.claimstriage.model.Urgency;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.List;

/**
 * Clasificador sencillo basado en palabras clave. No usa IA: sirve para arrancar
 * la aplicación sin clave de API y para las pruebas.
 */
@Component
@ConditionalOnProperty(name = "llm.provider", havingValue = "local", matchIfMissing = true)
public class RuleBasedLlmClient implements LlmClient {

    private static final List<String> PALABRAS_URGENTES =
            List.of("herido", "heridos", "hospital", "urgente", "incendio", "inundacion", "ambulancia");

    @Override
    public LlmResult analyze(String claimText) {
        String texto = normalizar(claimText);
        Category categoria = detectarCategoria(texto);
        Urgency urgencia = detectarUrgencia(texto, categoria);
        return new LlmResult(categoria, urgencia, resumir(claimText), respuestaPara(categoria));
    }

    @Override
    public String name() {
        return "local";
    }

    // El orden importa: "me robaron el coche" no es un accidente, así que miro el robo primero
    private Category detectarCategoria(String texto) {
        if (contieneAlguna(texto, "robo", "robaron", "hurto", "ladron")) {
            return Category.ROBO;
        }
        if (contieneAlguna(texto, "choque", "colision", "atropello", "accidente", "alcance")) {
            return Category.ACCIDENTE_TRAFICO;
        }
        if (contieneAlguna(texto, "gotera", "inundacion", "incendio", "tuberia", "humedad", "vivienda")) {
            return Category.DANOS_HOGAR;
        }
        if (contieneAlguna(texto, "hospital", "medico", "operacion", "tratamiento", "ambulancia")) {
            return Category.SALUD;
        }
        return Category.OTROS;
    }

    private Urgency detectarUrgencia(String texto, Category categoria) {
        if (contieneAlguna(texto, PALABRAS_URGENTES.toArray(new String[0]))) {
            return Urgency.ALTA;
        }
        if (categoria == Category.OTROS) {
            return Urgency.BAJA;
        }
        return Urgency.MEDIA;
    }

    private String resumir(String texto) {
        String limpio = texto.trim().replaceAll("\\s+", " ");
        return limpio.length() <= 200 ? limpio : limpio.substring(0, 197) + "...";
    }

    private String respuestaPara(Category categoria) {
        return switch (categoria) {
            case ACCIDENTE_TRAFICO -> "Hemos recibido su comunicación sobre el accidente. Un gestor revisará el parte "
                    + "y se pondrá en contacto con usted para pedirle la documentación necesaria.";
            case ROBO -> "Lamentamos lo ocurrido. Para tramitar el robo necesitaremos la copia de la denuncia. "
                    + "Un gestor se pondrá en contacto con usted.";
            case DANOS_HOGAR -> "Hemos recibido su aviso por los daños en la vivienda. Un gestor revisará el caso "
                    + "y le indicará los siguientes pasos.";
            case SALUD -> "Hemos recibido su solicitud. Un gestor revisará su póliza y le contestará "
                    + "lo antes posible.";
            case OTROS -> "Hemos recibido su mensaje. Un gestor lo revisará y le responderá en cuanto sea posible.";
        };
    }

    private boolean contieneAlguna(String texto, String... palabras) {
        for (String palabra : palabras) {
            if (texto.contains(palabra)) {
                return true;
            }
        }
        return false;
    }

    private String normalizar(String texto) {
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase();
    }
}

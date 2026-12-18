# Claims Triage

[![CI](https://github.com/JotaP86/claims-triage/actions/workflows/ci.yml/badge.svg)](https://github.com/JotaP86/claims-triage/actions/workflows/ci.yml)

API REST hecha con Spring Boot que recibe el texto de una reclamación de un cliente de una aseguradora y devuelve su categoría, su urgencia, un resumen corto y una respuesta sugerida para el cliente.

Para clasificar se puede usar un modelo de lenguaje (API de Anthropic) o un clasificador sencillo por palabras clave que funciona sin clave de API. Es un proyecto personal para practicar Spring Boot y la integración con APIs de IA. No está pensado para usarse con reclamaciones reales.

## Qué hace

1. Recibe un texto por `POST /api/claims/analyze`.
2. Lo valida (no vacío, máximo 5000 caracteres).
3. Se lo pasa al proveedor de IA configurado.
4. Comprueba que la respuesta tiene el formato esperado.
5. Guarda el análisis en una base de datos H2 en memoria y lo devuelve.

También hay una página sencilla en `http://localhost:8080` para probarlo desde el navegador, sin Postman ni curl.

## Tecnologías

- Java 21
- Spring Boot 3.5 (Web, Data JPA, Validation)
- H2 (en memoria)
- RestClient de Spring para llamar a la API de Anthropic
- JUnit 5, Mockito y MockMvc para los tests
- Maven (con Maven Wrapper) y GitHub Actions

## Cómo ejecutarlo

Solo necesitas Java 21. El proyecto incluye Maven Wrapper (`mvnw`), que descarga Maven la primera vez que lo usas.

```bash
git clone https://github.com/JotaP86/claims-triage.git
cd claims-triage
./mvnw spring-boot:run
```

En Windows, usa `mvnw.cmd` en lugar de `./mvnw`. Si ya tienes Maven instalado, también vale `mvn spring-boot:run`.

Por defecto usa el modo `local` (palabras clave), así que no hace falta ninguna clave. La aplicación arranca en `http://localhost:8080`.

### Usar un modelo de lenguaje

```bash
export LLM_PROVIDER=anthropic
export ANTHROPIC_API_KEY=tu_clave
./mvnw spring-boot:run
```

El modelo por defecto está en `application.properties` y se puede cambiar con la variable `ANTHROPIC_MODEL`. Si falta la clave, la aplicación no arranca y lo dice en el error. La clave no se guarda en ningún fichero del proyecto.

Usar la API de Anthropic tiene coste según el uso.

## Endpoints

| Método | Ruta | Qué hace |
|--------|------|----------|
| POST | `/api/claims/analyze` | Analiza un texto y guarda el resultado (201) |
| GET | `/api/claims` | Lista los análisis, del más reciente al más antiguo |
| GET | `/api/claims/{id}` | Devuelve un análisis (404 si no existe) |

Ejemplo:

```bash
curl -X POST http://localhost:8080/api/claims/analyze \
  -H "Content-Type: application/json" \
  -d '{"text": "Ayer me robaron el coche de la puerta de casa"}'
```

Respuesta (`201 Created`, formateada para leerla mejor):

```json
{
  "id": 1,
  "category": "ROBO",
  "urgency": "MEDIA",
  "summary": "Ayer me robaron el coche de la puerta de casa",
  "suggestedReply": "Lamentamos lo ocurrido. Para tramitar el robo necesitaremos la copia de la denuncia. Un gestor se pondrá en contacto con usted.",
  "provider": "local",
  "createdAt": "2026-12-18T20:02:04.358851233Z"
}
```

Errores:

- `400` si el texto está vacío, es demasiado largo, el JSON no es válido o el id no es un número.
- `404` si el id no existe.
- `500` si ocurre un error inesperado.
- `502` si el modelo falla o devuelve algo que no se puede usar.

Todos los errores tienen el mismo formato: `{"error": "...", "details": [...]}`.

## Estructura

```
src/main/java/dev/jotap86/claimstriage
├── model        Entidad ClaimAnalysis y enums Category y Urgency
├── repository   Acceso a la base de datos (Spring Data JPA)
├── llm          Interfaz LlmClient y sus dos implementaciones
├── service      Lógica de la aplicación
└── web          Controlador, objetos de entrada y salida, gestión de errores
```

## Tests

```bash
./mvnw verify
```

Con Maven instalado: `mvn verify`.

- Clasificador por palabras clave (`RuleBasedLlmClientTest`).
- Cliente de Anthropic con respuestas simuladas con `MockRestServiceServer`: respuesta correcta, JSON dentro de un bloque de código, categoría inventada, respuesta sin JSON, error del servidor y arranque sin clave (`AnthropicLlmClientTest`).
- Servicio con Mockito (`ClaimServiceTest`).
- Controlador con MockMvc: 201, 400, 404, 500, 502 y listado.

Los tests no llaman a la API real de Anthropic, así que no necesitan clave ni cuestan dinero. GitHub Actions los ejecuta en cada push y en cada pull request.

## Decisiones

- **Interfaz `LlmClient`.** El servicio no sabe qué proveedor hay detrás. Así puedo probarlo sin red y añadir otro proveedor sin tocar el servicio.
- **Se valida lo que devuelve el modelo.** Una respuesta de un modelo puede venir mal formada o con una categoría inventada. Si no encaja con los enums, se rechaza y se devuelve un 502 en lugar de guardar datos raros.
- **El texto del cliente va aparte de las instrucciones.** Va en el mensaje del usuario y el prompt dice que es solo un dato a clasificar. Reduce el riesgo de que alguien escriba "ignora tus instrucciones" dentro de la reclamación, pero no lo elimina.
- **Sin `@Transactional` en el servicio.** No quiero tener una transacción abierta mientras espero la respuesta de una API externa.
- **La página usa `textContent`.** El texto que escribe el usuario no se interpreta como HTML.
- **Los errores no enseñan detalles internos.** El detalle va al log y el cliente recibe un mensaje general.

## Limitaciones

- La base de datos es en memoria: al parar la aplicación se pierden los datos.
- No hay autenticación.
- No usar con datos personales reales: el texto se envía a una API externa.
- El clasificador local es muy básico y se equivoca con frases que no usen sus palabras clave.
- No tiene reintentos ni límite de peticiones.
- No he medido la calidad de las clasificaciones del modelo con un conjunto de ejemplos.

## Siguientes pasos

- Cambiar H2 por PostgreSQL con Docker Compose.
- Añadir un pequeño conjunto de reclamaciones de ejemplo para comparar el clasificador local con el modelo.
- Paginar el listado.
- Añadir autenticación.

## Licencia

MIT

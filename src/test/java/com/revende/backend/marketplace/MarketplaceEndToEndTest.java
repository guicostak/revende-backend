package com.revende.backend.marketplace;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Catálogo e marketplace de ponta a ponta, contra Postgres de verdade: é aqui que as
 * consultas nativas da vitrine e as constraints da V5 são provadas.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class MarketplaceEndToEndTest {

    @Container
    @SuppressWarnings("resource")
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18-alpine");

    @DynamicPropertySource
    static void configuracao(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("revende.jwt.secret", () -> "segredo-de-teste-com-mais-de-32-bytes-para-hs256");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void shouldRunTheWholeListingLifecycle() throws Exception {
        String vendedora = registrar("Carla Dias", "carla@exemplo.com");
        String estranho = registrar("Davi Rocha", "davi@exemplo.com");

        long eventoId = criarEvento(vendedora, "Festival das Águas", "Recife", "Festival");
        long outroEventoId = criarEvento(vendedora, "Peça de Domingo", "Natal", "Teatro");

        long anuncioId = publicar(vendedora, eventoId, "INTEIRA", 2)
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, containsString("/api/listings/")))
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.sellerName").value("Carla Dias"))
                .andExpect(jsonPath("$.event.name").value("Festival das Águas"))
                .andReturn()
                .getResponse()
                .getContentAsString()
                .transform(this::id);
        publicar(vendedora, outroEventoId, "MEIA", 1).andExpect(status().isCreated());

        // Vitrine pública: evento embutido, vendedor sem dado de contato.
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].event.city").exists())
                .andExpect(content().string(not(containsString("carla@exemplo.com"))));

        // Filtros se somam: termo livre, cidade e evento.
        mockMvc.perform(get("/api/listings").param("q", "águas")).andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/listings").param("q", "teatro")).andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/listings").param("city", "recife")).andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/listings").param("city", "recife").param("q", "teatro"))
                .andExpect(jsonPath("$.content", hasSize(0)));
        mockMvc.perform(get("/api/listings").param("eventId", String.valueOf(outroEventoId)))
                .andExpect(jsonPath("$.content[0].ticketType").value("MEIA"));
        // Grade da home: uma oferta por evento, a mais barata, com a contagem do evento.
        publicar(vendedora, eventoId, "VIP", 1, "120.00").andExpect(status().isCreated());
        mockMvc.perform(get("/api/listings").param("onePerEvent", "true"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[?(@.event.name == 'Festival das Águas')].price")
                        .value(120.0))
                .andExpect(jsonPath("$.content[?(@.event.name == 'Festival das Águas')].eventOfferCount")
                        .value(2));
        mockMvc.perform(get("/api/listings").param("eventId", String.valueOf(eventoId)))
                .andExpect(jsonPath("$.totalElements").value(2));
        mockMvc.perform(get("/api/listings/{id}", anuncioId))
                .andExpect(jsonPath("$.eventOfferCount").doesNotExist());
        cancelar(vendedora, eventoId);

        mockMvc.perform(get("/api/listings/cities")).andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(get("/api/events"))
                .andExpect(jsonPath("$.totalElements").value(2));
        mockMvc.perform(get("/api/events").param("name", "ÁGUAS")).andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/events"))
                .andExpect(jsonPath("$.totalElements").value(2));
        mockMvc.perform(get("/api/events").param("name", "ÁGUAS")).andExpect(jsonPath("$.content", hasSize(1)));

        // Só quem vende altera; posse antes de estado.
        mockMvc.perform(patch("/api/listings/{id}/sold", anuncioId).header(HttpHeaders.AUTHORIZATION, estranho))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/listings/{id}", anuncioId).header(HttpHeaders.AUTHORIZATION, estranho))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/listings/{id}/sold", anuncioId).header(HttpHeaders.AUTHORIZATION, vendedora))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VENDIDO"));

        // Estado terminal não volta, e cancelar não apaga a venda.
        mockMvc.perform(patch("/api/listings/{id}/sold", anuncioId).header(HttpHeaders.AUTHORIZATION, vendedora))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/api/listings/{id}", anuncioId).header(HttpHeaders.AUTHORIZATION, vendedora))
                .andExpect(status().isConflict());

        // Some da vitrine, continua acessível pelo link e no histórico de quem vende.
        mockMvc.perform(get("/api/listings"))
                .andExpect(jsonPath("$.totalElements").value(1));
        mockMvc.perform(get("/api/listings/{id}", anuncioId))
                .andExpect(jsonPath("$.status").value("VENDIDO"));
        // Histórico completo: o vendido, o ativo e o VIP cancelado lá em cima.
        mockMvc.perform(get("/api/listings/me").header(HttpHeaders.AUTHORIZATION, vendedora))
                .andExpect(jsonPath("$.totalElements").value(3));
        mockMvc.perform(get("/api/listings/me").header(HttpHeaders.AUTHORIZATION, estranho))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void shouldGuardTheEdgesOfTheApi() throws Exception {
        String vendedor = registrar("Edu Prado", "edu@exemplo.com");

        // `/me` sem token é 401, não 500 (furo de UC-08 na v1).
        mockMvc.perform(get("/api/listings/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/events/abc")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/events/999999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/999999")).andExpect(status().isNotFound());

        publicar(vendedor, 999_999L, "INTEIRA", 1).andExpect(status().isNotFound());

        long eventoId = criarEvento(vendedor, "Show de Ontem", "Manaus", "Show");
        publicar(vendedor, eventoId, "CAMAROTE", 1)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("INTEIRA, MEIA, VIP, BACKSTAGE")));

        // Evento que já começou: some da busca e não aceita anúncio novo.
        jdbc.update(
                "UPDATE events SET starts_at = ? WHERE id = ?",
                java.sql.Timestamp.from(Instant.now().minus(1, ChronoUnit.HOURS)),
                eventoId);
        publicar(vendedor, eventoId, "INTEIRA", 1).andExpect(status().isConflict());
        mockMvc.perform(get("/api/events").param("city", "Manaus"))
                .andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get("/api/events/{id}", eventoId)).andExpect(status().isOk());

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sem token\"}"))
                .andExpect(status().isUnauthorized());
    }

    private String registrar(String nome, String email) throws Exception {
        String resposta = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"%s\",\"email\":\"%s\",\"password\":\"senhaSegura1\"}"
                                .formatted(nome, email)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return "Bearer " + json.readTree(resposta).get("token").asText();
    }

    private long criarEvento(String token, String nome, String cidade, String categoria) throws Exception {
        String data = Instant.now().plus(10, ChronoUnit.DAYS).toString();
        return mockMvc.perform(post("/api/events")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"%s","date":"%s","venue":"Arena","city":"%s","category":"%s"}
                                """
                                        .formatted(nome, data, cidade, categoria)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString()
                .transform(this::id);
    }

    private ResultActions publicar(String token, long eventoId, String tipo, int quantidade) throws Exception {
        return publicar(token, eventoId, tipo, quantidade, "150.00");
    }

    // Cancela o anúncio mais barato do evento, para o teste seguir com a vitrine de antes.
    private void cancelar(String token, long eventoId) throws Exception {
        long id = mockMvc.perform(get("/api/listings")
                        .param("eventId", String.valueOf(eventoId))
                        .param("onePerEvent", "true"))
                .andReturn()
                .getResponse()
                .getContentAsString()
                .transform(corpo -> {
                    try {
                        return json.readTree(corpo)
                                .get("content")
                                .get(0)
                                .get("id")
                                .asLong();
                    } catch (Exception exception) {
                        throw new IllegalStateException(exception);
                    }
                });
        mockMvc.perform(delete("/api/listings/{id}", id).header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isNoContent());
    }

    private ResultActions publicar(String token, long eventoId, String tipo, int quantidade, String preco)
            throws Exception {
        return mockMvc.perform(post("/api/listings")
                .header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                        """
                        {"eventId":%d,"ticketType":"%s","originalPrice":200.00,"price":%s,"quantity":%d}
                        """
                                .formatted(eventoId, tipo, preco, quantidade)));
    }

    private long id(String corpo) {
        try {
            JsonNode node = json.readTree(corpo);
            return node.get("id").asLong();
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}

package com.revende.backend.marketplace;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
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

        long eventoId = criarEvento(vendedora, "Festival das Águas", "Recife", "festivais");
        long outroEventoId = criarEvento(vendedora, "Peça de Domingo", "Natal", "teatro");

        long anuncioId = publicar(vendedora, eventoId, "Inteira", 2)
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, containsString("/api/listings/")))
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.sellerName").value("Carla Dias"))
                // Conta nova não tem foto: o campo nem vai, e o front mostra a inicial.
                .andExpect(jsonPath("$.sellerPictureUrl").doesNotExist())
                .andExpect(jsonPath("$.event.name").value("Festival das Águas"))
                .andReturn()
                .getResponse()
                .getContentAsString()
                .transform(this::id);
        publicar(vendedora, outroEventoId, "Meia-entrada", 1).andExpect(status().isCreated());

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
                .andExpect(jsonPath("$.content[0].tipoDeIngresso.nome").value("Meia-entrada"))
                .andExpect(jsonPath("$.content[0].tipoDeIngresso.meiaEntrada").value(true));
        // Grade da home: uma oferta por evento, a mais barata, com a contagem do evento.
        publicar(vendedora, eventoId, "Inteira", 1, "120.00").andExpect(status().isCreated());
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
        // Busca sem acento nem caixa, no nome, no local e na cidade; as palavras se somam.
        mockMvc.perform(get("/api/events").param("q", "ÁGUAS")).andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/events").param("q", "festival aguas"))
                .andExpect(jsonPath("$.content[0].name").value("Festival das Águas"));
        mockMvc.perform(get("/api/events").param("q", "natal  ARENA domingo"))
                .andExpect(jsonPath("$.content[*].name", contains("Peça de Domingo")));
        mockMvc.perform(get("/api/events").param("q", "natal festival")).andExpect(jsonPath("$.content", hasSize(0)));
        mockMvc.perform(get("/api/events").param("q", "natal")).andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/events").param("q", "100%")).andExpect(jsonPath("$.content", hasSize(0)));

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
    void shouldServeTheCuratedCategoriesInDisplayOrderWithoutToken() throws Exception {
        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("max-age=3600")))
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[0].slug").value("shows"))
                .andExpect(jsonPath("$[0].nome").value("Shows"))
                .andExpect(jsonPath("$[2].slug").value("esportes"))
                .andExpect(jsonPath("$[4].nome").value("Teatro e espetáculos"))
                .andExpect(jsonPath("$[6].slug").value("infantil"))
                .andExpect(jsonPath("$[*].slug", not(hasItem("concertos"))))
                .andExpect(jsonPath("$[0].id").doesNotExist());
    }

    @Test
    void shouldServeOnlyThePlatformsThatAcceptResaleInAlphabeticalOrder() throws Exception {
        // A Uhuu suspensa sai da lista; volta ao fim do teste porque o banco é compartilhado.
        jdbc.update("UPDATE parceiros SET status = 'SUSPENSO' WHERE slug = 'uhuu'");
        try {
            mockMvc.perform(get("/api/parceiros"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("max-age=3600")))
                    .andExpect(jsonPath("$", hasSize(7)))
                    .andExpect(jsonPath("$[0].slug").value("bilheteria-digital"))
                    .andExpect(jsonPath("$[0].nome").value("Bilheteria Digital"))
                    .andExpect(jsonPath("$[0].logoUrl").value("/img/parceiros/bilheteria-digital.png"))
                    .andExpect(jsonPath("$[?(@.slug == 'ingresse')].logoUrl", hasItem("/img/parceiros/ingresse.png")))
                    .andExpect(
                            jsonPath("$[?(@.slug == 'blueticket')].logoUrl", hasItem("/img/parceiros/blueticket.png")))
                    .andExpect(jsonPath("$[*].slug", hasItem("sympla")))
                    .andExpect(jsonPath("$[*].slug", not(hasItem("uhuu"))))
                    .andExpect(jsonPath("$[0].id").doesNotExist());
        } finally {
            jdbc.update("UPDATE parceiros SET status = 'ATIVO' WHERE slug = 'uhuu'");
        }
    }

    @Test
    void shouldRequireThePlatformOfTheTicketToCreateAnEventAndToPublish() throws Exception {
        String vendedor = registrar("Rita", "rita@example.com");

        long eventoId = criarEvento(vendedor, "Noite do Parceiro", "Recife", "shows");
        mockMvc.perform(get("/api/events/{id}", eventoId))
                .andExpect(jsonPath("$.parceiro.slug").value("sympla"))
                .andExpect(jsonPath("$.parceiro.nome").value("Sympla"))
                .andExpect(jsonPath("$.parceiro.logoUrl").value("/img/parceiros/sympla.svg"))
                .andExpect(jsonPath("$.aceitaAnuncio").value(true));

        String data = Instant.now().plus(10, ChronoUnit.DAYS).toString();
        for (String[] caso : new String[][] {
            {"", "Escolha a plataforma do ingresso."}, {"rock-in-rio", "Escolha uma plataforma da lista."}
        }) {
            String parceiro = caso[0].isEmpty() ? "" : ",\"parceiro\":\"" + caso[0] + "\"";
            mockMvc.perform(post("/api/events")
                            .header(HttpHeaders.AUTHORIZATION, vendedor)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(
                                    "{\"name\":\"Sem plataforma\",\"date\":\"%s\",\"venue\":\"Arena\",\"city\":\"Recife\",\"categoria\":\"shows\"%s}"
                                            .formatted(data, parceiro)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fields.parceiro").value(caso[1]));
        }

        // Organizador proibiu a troca: o evento continua visível, mas não aceita anúncio.
        jdbc.update("UPDATE events SET transferencia_permitida = FALSE WHERE id = ?", eventoId);
        mockMvc.perform(get("/api/events/{id}", eventoId))
                .andExpect(jsonPath("$.aceitaAnuncio").value(false));
        publicar(vendedor, eventoId, "Inteira", 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("não aceita anúncio")));

        // Evento de antes da V11, sem parceiro: também não.
        jdbc.update("UPDATE events SET transferencia_permitida = NULL, parceiro_id = NULL WHERE id = ?", eventoId);
        mockMvc.perform(get("/api/events/{id}", eventoId))
                .andExpect(jsonPath("$.parceiro").doesNotExist())
                .andExpect(jsonPath("$.aceitaAnuncio").value(false));
        publicar(vendedor, eventoId, "Inteira", 1).andExpect(status().isConflict());

        // Os testes desta classe dividem o banco, e outros contam os eventos.
        jdbc.update("DELETE FROM events WHERE id = ?", eventoId);
    }

    @Test
    void shouldGuardTheEdgesOfTheApi() throws Exception {
        String vendedor = registrar("Edu Prado", "edu@exemplo.com");

        // `/me` sem token é 401, não 500 (furo de UC-08 na v1).
        mockMvc.perform(get("/api/listings/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/events/abc")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/events/999999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/999999")).andExpect(status().isNotFound());

        publicarComTipo(vendedor, 999_999L, 1L).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/events/999999/tipos-de-ingresso")).andExpect(status().isNotFound());

        long eventoId = criarEvento(vendedor, "Show de Ontem", "Manaus", "shows");
        long outroEvento = criarEvento(vendedor, "Show de Amanhã", "Manaus", "shows");
        // Tipo de outro evento: erro no campo, não anúncio com o tipo errado.
        publicarComTipo(vendedor, eventoId, tipoId(outroEvento, "Inteira"))
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.fields.tipoDeIngressoId").value("Escolha um dos tipos de ingresso deste evento."));
        jdbc.update("DELETE FROM events WHERE id = ?", outroEvento);

        // Evento que já começou: some da busca e não aceita anúncio novo.
        jdbc.update(
                "UPDATE events SET starts_at = ? WHERE id = ?",
                java.sql.Timestamp.from(Instant.now().minus(1, ChronoUnit.HOURS)),
                eventoId);
        publicar(vendedor, eventoId, "Inteira", 1).andExpect(status().isConflict());
        mockMvc.perform(get("/api/events").param("city", "Manaus"))
                .andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get("/api/events/{id}", eventoId)).andExpect(status().isOk());

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sem token\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldListTheTicketTypesOfEachEventInItsOwnOrder() throws Exception {
        String vendedor = registrar("Lia", "lia@example.com");
        String data = Instant.now().plus(10, ChronoUnit.DAYS).toString();

        // Sem lista, o evento nasce com os dois que a lei garante.
        long padrao = criarEvento(vendedor, "Show Padrão", "Belém", "shows");
        mockMvc.perform(get("/api/events/{id}/tipos-de-ingresso", padrao))
                .andExpect(jsonPath("$[*].nome", contains("Inteira", "Meia-entrada")))
                .andExpect(jsonPath("$[*].meiaEntrada", contains(false, true)));

        long proprio = id(mockMvc.perform(post("/api/events")
                        .header(HttpHeaders.AUTHORIZATION, vendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"Show com Setores","date":"%s","venue":"Arena","city":"Belém","categoria":"shows",
                                 "parceiro":"sympla","tiposDeIngresso":[{"nome":"Pista"},
                                 {"nome":" Pista — Meia-entrada ","meiaEntrada":true},{"nome":"Camarote"}]}
                                """
                                        .formatted(data)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString());
        mockMvc.perform(get("/api/events/{id}/tipos-de-ingresso", proprio))
                .andExpect(jsonPath("$[*].nome", contains("Pista", "Pista — Meia-entrada", "Camarote")))
                .andExpect(jsonPath("$[*].meiaEntrada", contains(false, true, false)));

        publicar(vendedor, proprio, "Camarote", 1).andExpect(status().isCreated());
        mockMvc.perform(get("/api/listings").param("eventId", String.valueOf(proprio)))
                .andExpect(jsonPath("$.content[0].tipoDeIngresso.nome").value("Camarote"))
                .andExpect(jsonPath("$.content[0].tipoDeIngresso.meiaEntrada").value(false));

        // Dois com o mesmo nome: quem anuncia não saberia qual escolher.
        mockMvc.perform(post("/api/events")
                        .header(HttpHeaders.AUTHORIZATION, vendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"Repetido","date":"%s","venue":"Arena","city":"Belém","categoria":"shows",
                                 "parceiro":"sympla","tiposDeIngresso":[{"nome":"Pista"},{"nome":"pista"}]}
                                """
                                        .formatted(data)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.tiposDeIngresso")
                        .value("Cada tipo de ingresso precisa de um nome diferente."));

        // Os testes desta classe dividem o banco: sai daqui sem deixar evento na vitrine.
        jdbc.update("DELETE FROM ticket_listings WHERE event_id IN (?, ?)", padrao, proprio);
        jdbc.update("DELETE FROM events WHERE id IN (?, ?)", padrao, proprio);
    }

    @Test
    void shouldPutTheEventsWithMoreSellersFirstWeighingHowSoonTheyHappen() throws Exception {
        String bia = registrar("Bia", "bia@example.com");
        String caio = registrar("Caio", "caio@example.com");

        long vazio = criarEvento(bia, "Sem Ninguém Vendendo", "Palmas", "shows", 2);
        long logo = criarEvento(bia, "Daqui a Pouco", "Palmas", "shows", 3);
        long mes = criarEvento(bia, "Lote Dividido", "Palmas", "shows", 30);
        long longe = criarEvento(bia, "Dois Vendendo", "Palmas", "shows", 60);

        publicar(bia, logo, "Inteira", 1).andExpect(status().isCreated());
        // Uma pessoa com três anúncios conta como uma: 1 × 30 / (30 + 30) = 0,5.
        for (int i = 0; i < 3; i++) {
            publicar(caio, mes, "Inteira", 1).andExpect(status().isCreated());
        }
        // Duas pessoas, mais longe: 2 × 30 / (30 + 60) ≈ 0,67. Daqui a 3 dias, uma vale ≈ 0,91.
        publicar(bia, longe, "Inteira", 1).andExpect(status().isCreated());
        publicar(caio, longe, "Meia-entrada", 1).andExpect(status().isCreated());

        mockMvc.perform(get("/api/events").param("city", "Palmas").param("ordem", "relevancia"))
                .andExpect(jsonPath(
                        "$.content[*].name",
                        contains("Daqui a Pouco", "Dois Vendendo", "Lote Dividido", "Sem Ninguém Vendendo")))
                .andExpect(jsonPath("$.totalElements").value(4));
        // Sem `ordem`, continua a agenda; a busca por palavras também ordena por relevância.
        mockMvc.perform(get("/api/events").param("city", "Palmas"))
                .andExpect(jsonPath(
                        "$.content[*].name",
                        contains("Sem Ninguém Vendendo", "Daqui a Pouco", "Lote Dividido", "Dois Vendendo")));
        mockMvc.perform(get("/api/events").param("q", "palmas vend").param("ordem", "RELEVANCIA"))
                .andExpect(jsonPath("$.content[*].name", contains("Dois Vendendo", "Sem Ninguém Vendendo")));
        // Anúncio que saiu da vitrine não conta.
        jdbc.update("UPDATE ticket_listings SET status = 'CANCELADO' WHERE event_id = ?", logo);
        mockMvc.perform(get("/api/events").param("city", "Palmas").param("ordem", "relevancia"))
                .andExpect(jsonPath("$.content[0].name").value("Dois Vendendo"))
                .andExpect(jsonPath("$.content[3].name").value("Daqui a Pouco"));

        // O /anunciar escolhe a plataforma antes do evento: só os eventos dela.
        mockMvc.perform(get("/api/events").param("city", "Palmas").param("parceiro", "sympla"))
                .andExpect(jsonPath("$.totalElements").value(4));
        jdbc.update(
                "UPDATE events SET parceiro_id = (SELECT id FROM parceiros WHERE slug = 'eventim') WHERE id = ?",
                longe);
        mockMvc.perform(get("/api/events")
                        .param("city", "Palmas")
                        .param("parceiro", "eventim")
                        .param("ordem", "relevancia"))
                .andExpect(jsonPath("$.content[*].name", contains("Dois Vendendo")));
        mockMvc.perform(get("/api/events").param("parceiro", "nao-existe"))
                .andExpect(jsonPath("$.totalElements").value(0));

        mockMvc.perform(get("/api/events").param("ordem", "popular"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Valor inválido para 'ordem'."));

        jdbc.update("DELETE FROM ticket_listings WHERE event_id IN (?, ?, ?, ?)", vazio, logo, mes, longe);
        jdbc.update("DELETE FROM events WHERE id IN (?, ?, ?, ?)", vazio, logo, mes, longe);
    }

    @Test
    void shouldLinkTheEventToOneCuratedCategoryAndRejectAnyOther() throws Exception {
        String vendedor = registrar("Paula", "paula@example.com");

        // O nome da categoria vai para o texto antigo, que a vitrine ainda lê.
        long eventoId = criarEvento(vendedor, "Rindo à Toa", "Curitiba", "stand-up");
        mockMvc.perform(get("/api/events/{id}", eventoId))
                .andExpect(jsonPath("$.category").value("Stand-up"));

        // A vitrine filtra pela categoria do evento, pelo slug — não pelo texto. Os testes
        // desta classe dividem o banco: a checagem é "só daquela categoria", não uma contagem.
        publicar(vendedor, eventoId, "Inteira", 1).andExpect(status().isCreated());
        mockMvc.perform(get("/api/listings").param("categoria", "stand-up"))
                .andExpect(jsonPath("$.content[*].event.id", hasItem((int) eventoId)))
                .andExpect(jsonPath("$.content[*].event.category", everyItem(is("Stand-up"))));
        mockMvc.perform(get("/api/listings").param("categoria", "teatro"))
                .andExpect(jsonPath("$.content[*].event.id", not(hasItem((int) eventoId))))
                .andExpect(jsonPath("$.content[*].event.category", everyItem(is("Teatro e espetáculos"))));
        mockMvc.perform(get("/api/listings").param("categoria", "nao-existe"))
                .andExpect(jsonPath("$.content", hasSize(0)));

        String data = Instant.now().plus(10, ChronoUnit.DAYS).toString();
        mockMvc.perform(post("/api/events")
                        .header(HttpHeaders.AUTHORIZATION, vendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"Fora da lista","date":"%s","venue":"Arena","city":"Curitiba","categoria":"rock","parceiro":"sympla"}
                                """
                                        .formatted(data)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.categoria").value("Escolha uma categoria da lista."));

        mockMvc.perform(post("/api/events")
                        .header(HttpHeaders.AUTHORIZATION, vendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"Sem categoria","date":"%s","venue":"Arena","city":"Curitiba","parceiro":"sympla"}
                                """
                                        .formatted(data)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.categoria").value("Escolha a categoria."));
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
        return criarEvento(token, nome, cidade, categoria, 10);
    }

    private long criarEvento(String token, String nome, String cidade, String categoria, int diasAteOEvento)
            throws Exception {
        String data = Instant.now().plus(diasAteOEvento, ChronoUnit.DAYS).toString();
        return mockMvc.perform(post("/api/events")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"%s","date":"%s","venue":"Arena","city":"%s","categoria":"%s","parceiro":"sympla"}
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
        return publicarComTipo(token, eventoId, tipoId(eventoId, tipo), quantidade, preco);
    }

    private ResultActions publicarComTipo(String token, long eventoId, long tipoId) throws Exception {
        return publicarComTipo(token, eventoId, tipoId, 1, "150.00");
    }

    private ResultActions publicarComTipo(String token, long eventoId, long tipoId, int quantidade, String preco)
            throws Exception {
        return mockMvc.perform(post("/api/listings")
                .header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                        """
                        {"eventId":%d,"tipoDeIngressoId":%d,"originalPrice":200.00,"price":%s,"quantity":%d}
                        """
                                .formatted(eventoId, tipoId, preco, quantidade)));
    }

    // O id do tipo pelo nome, como o front faz: lê a lista do evento e escolhe.
    private long tipoId(long eventoId, String nome) throws Exception {
        String corpo = mockMvc.perform(get("/api/events/{id}/tipos-de-ingresso", eventoId))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        for (JsonNode tipo : json.readTree(corpo)) {
            if (tipo.get("nome").asText().equals(nome)) {
                return tipo.get("id").asLong();
            }
        }
        throw new IllegalStateException("O evento " + eventoId + " não vende " + nome);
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

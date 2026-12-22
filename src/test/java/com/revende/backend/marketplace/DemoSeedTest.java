package com.revende.backend.marketplace;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Os dados de demonstração (`db/demo`) aplicam e montam uma vitrine cheia e coerente. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class DemoSeedTest {

    @Container
    @SuppressWarnings("resource")
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18-alpine");

    @DynamicPropertySource
    static void configuracao(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        // Como no Render: a pasta de demonstração entra pelas locations do Flyway, sem perfil.
        registry.add("spring.flyway.locations", () -> "classpath:db/migration,classpath:db/demo");
        registry.add("revende.jwt.secret", () -> "segredo-de-teste-com-mais-de-32-bytes-para-hs256");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Flyway flyway;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void shouldFillTheShowcaseWithActiveListingsAcrossCategories() throws Exception {
        // 27 eventos; a roda de samba é "hoje às 22h" e some da vitrine depois desse horário,
        // por isso a contagem aceita 26 ou 27.
        mockMvc.perform(get("/api/listings").param("onePerEvent", "true").param("size", "60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements", allOf(greaterThanOrEqualTo(26), lessThanOrEqualTo(27))))
                .andExpect(jsonPath("$.content[*].status", everyItem(is("ATIVO"))))
                .andExpect(jsonPath("$.content[*].event.name", hasItem("Festival Maré Alta")));

        // O festival tem seis ofertas ativas — a vendida não conta.
        mockMvc.perform(get("/api/listings").param("q", "Maré Alta").param("size", "60"))
                .andExpect(jsonPath("$.totalElements").value(6));

        // Parte dos vendedores tem foto e parte não: a vitrine precisa dos dois casos.
        mockMvc.perform(get("/api/listings").param("size", "60"))
                .andExpect(
                        jsonPath("$.content[*].sellerPictureUrl", hasItem(startsWith("https://images.unsplash.com/"))))
                .andExpect(jsonPath("$.content[?(@.sellerName == 'Bruno Teixeira')].sellerPictureUrl")
                        .isEmpty());

        // Toda categoria da lista tem ao menos um evento à venda.
        for (String categoria :
                new String[] {"shows", "festivais", "esportes", "festas", "teatro", "stand-up", "infantil"}) {
            mockMvc.perform(get("/api/listings").param("categoria", categoria))
                    .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(1)));
        }
    }

    @Test
    void shouldGiveEveryDemoEventTheTicketPlatformThatIssuedIt() {
        Integer semParceiro = jdbc.queryForObject(
                "SELECT count(*) FROM events WHERE id >= 100001 AND parceiro_id IS NULL", Integer.class);
        assertThat(semParceiro).isZero();

        // O rodízio espalha os eventos por toda a lista de esboço.
        Integer parceirosUsados =
                jdbc.queryForObject("SELECT count(DISTINCT parceiro_id) FROM events WHERE id >= 100001", Integer.class);
        Integer parceiros = jdbc.queryForObject("SELECT count(*) FROM parceiros", Integer.class);
        assertThat(parceirosUsados).isEqualTo(parceiros).isEqualTo(8);

        // Só a Sympla tem as regras conferidas; nas outras, prazo e instruções ficam a confirmar.
        assertThat(jdbc.queryForObject(
                        "SELECT transfere_ate_horas_antes FROM parceiros WHERE slug = 'sympla'", Integer.class))
                .isEqualTo(24);
        assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM parceiros WHERE slug <> 'sympla' AND transfere_ate_horas_antes IS NOT NULL",
                        Integer.class))
                .isZero();
    }

    @Test
    void shouldReapplyOnEveryStartSoTheDatesNeverGetOld() throws Exception {
        // ${flyway:timestamp} tem resolução de segundo: espera o relógio virar.
        Thread.sleep(1100);
        assertThat(flyway.migrate().migrationsExecuted).isEqualTo(1);
    }
}

package com.revende.backend.marketplace;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Os dados de exemplo do perfil local aplicam e montam uma vitrine coerente. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
@Testcontainers
class LocalSeedTest {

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

    @Test
    void shouldShowOnlyActiveListingsOfUpcomingEvents() throws Exception {
        mockMvc.perform(get("/api/listings").param("size", "60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(12))
                .andExpect(jsonPath("$.content[*].status", everyItem(is("ATIVO"))))
                .andExpect(jsonPath("$.content[*].event.name", not(hasItem("Festival de Inverno"))))
                .andExpect(jsonPath("$.content[0].event.name").value("Festival Sons do Verão"));
        mockMvc.perform(get("/api/events"))
                .andExpect(jsonPath("$.totalElements").value(8));
        // Oito eventos com oferta; o festival tem três, e a mais barata é a meia de R$ 240.
        mockMvc.perform(get("/api/listings").param("onePerEvent", "true"))
                .andExpect(jsonPath("$.totalElements").value(8))
                .andExpect(jsonPath("$.content[0].price").value(240.0))
                .andExpect(jsonPath("$.content[0].eventOfferCount").value(3));
    }
}

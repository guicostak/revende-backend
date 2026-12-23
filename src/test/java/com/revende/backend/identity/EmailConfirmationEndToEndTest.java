package com.revende.backend.identity;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.revende.backend.identity.application.port.EmailConfirmationNotifierPort;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Confirmação de e-mail de ponta a ponta: cadastro, link, conta, reenvio. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class EmailConfirmationEndToEndTest {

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

    // O e-mail fica de fora: o teste captura o token que iria no link.
    @MockBean
    private EmailConfirmationNotifierPort notifier;

    private String cadastrar(String nome, String email) throws Exception {
        String resposta = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"%s","email":"%s","password":"senha123"}
                                """
                                        .formatted(nome, email)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return "Bearer " + resposta.replaceAll(".*\"token\"\\s*:\\s*\"([^\"]+)\".*", "$1");
    }

    private void confirmar(String token, int esperado) throws Exception {
        mockMvc.perform(post("/api/auth/confirm-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"%s\"}".formatted(token)))
                .andExpect(status().is(esperado));
    }

    @Test
    void shouldSendTheLinkOnSignUpAndConfirmOnce() throws Exception {
        String sessao = cadastrar("Carla Mendes Dias", "carla@exemplo.com");

        mockMvc.perform(get("/api/me").header(HttpHeaders.AUTHORIZATION, sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicName").value("Carla D."))
                .andExpect(jsonPath("$.name").value("Carla Mendes Dias"))
                .andExpect(jsonPath("$.emailVerified").value(false))
                .andExpect(jsonPath("$.memberSince").exists())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        verify(notifier).sendConfirmationLink(eq("carla@exemplo.com"), eq("Carla Mendes Dias"), token.capture());

        confirmar(token.getValue(), 204);
        mockMvc.perform(get("/api/me").header(HttpHeaders.AUTHORIZATION, sessao))
                .andExpect(jsonPath("$.emailVerified").value(true));

        // O link é de uso único, e um token inventado não serve.
        confirmar(token.getValue(), 400);
        confirmar("inventado", 400);

        // Conta confirmada não recebe outro e-mail.
        mockMvc.perform(post("/api/me/email-confirmation").header(HttpHeaders.AUTHORIZATION, sessao))
                .andExpect(status().isNoContent());
        verify(notifier, times(1)).sendConfirmationLink(eq("carla@exemplo.com"), anyString(), anyString());
    }

    @Test
    void shouldWaitBeforeSendingAnotherLinkAndRequireASession() throws Exception {
        String sessao = cadastrar("Davi Rocha", "davi@exemplo.com");

        mockMvc.perform(post("/api/me/email-confirmation").header(HttpHeaders.AUTHORIZATION, sessao))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER))
                .andExpect(jsonPath("$.message")
                        .value("Acabamos de enviar um e-mail. Espere um minuto para pedir outro."));

        mockMvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/me/email-confirmation")).andExpect(status().isUnauthorized());
    }
}

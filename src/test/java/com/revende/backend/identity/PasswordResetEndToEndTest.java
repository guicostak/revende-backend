package com.revende.backend.identity;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.revende.backend.identity.application.port.PasswordResetNotifierPort;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Recuperação de senha de ponta a ponta: pedido, link, troca, e o que deixa de valer. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PasswordResetEndToEndTest {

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

    // O SMTP fica de fora: o teste captura o token que seria enviado por e-mail.
    @MockBean
    private PasswordResetNotifierPort notifier;

    @Test
    void shouldResetPasswordOnceRevokeSessionsAndAcceptOnlyTheNewPassword() throws Exception {
        String sessao = enviar(
                "/api/auth/register",
                """
                {"name":"Bia Lima","email":"bia@exemplo.com","password":"senhaAntiga"}
                """,
                201);
        String refreshAntigo = sessao.replaceAll(".*\"refreshToken\"\\s*:\\s*\"([^\"]+)\".*", "$1");

        enviar("/api/auth/forgot-password", """
                {"email":"BIA@exemplo.com"}
                """, 204);

        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        verify(notifier).sendResetLink(eq("bia@exemplo.com"), eq("Bia Lima"), token.capture());

        enviar(
                "/api/auth/reset-password",
                """
                {"token":"%s","password":"senhaNova1"}
                """
                        .formatted(token.getValue()),
                204);

        // O link é de uso único.
        enviar(
                "/api/auth/reset-password",
                """
                {"token":"%s","password":"outraSenha2"}
                """
                        .formatted(token.getValue()),
                400);

        // Só a senha nova entra; a sessão aberta antes da troca não renova mais.
        enviar(
                "/api/auth/login",
                """
                {"email":"bia@exemplo.com","password":"senhaAntiga"}
                """,
                401);
        enviar(
                "/api/auth/login",
                """
                {"email":"bia@exemplo.com","password":"senhaNova1"}
                """,
                200);
        enviar(
                "/api/auth/refresh",
                """
                {"refreshToken":"%s"}
                """.formatted(refreshAntigo),
                401);
    }

    @Test
    void shouldAnswerTheSameForAnEmailWithoutAccount() throws Exception {
        enviar(
                "/api/auth/forgot-password",
                """
                {"email":"ninguem@exemplo.com"}
                """,
                204);

        verify(notifier, never()).sendResetLink(eq("ninguem@exemplo.com"), anyString(), anyString());
    }

    private String enviar(String rota, String corpo, int statusEsperado) throws Exception {
        return mockMvc.perform(
                        post(rota).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().is(statusEsperado))
                .andReturn()
                .getResponse()
                .getContentAsString();
    }
}

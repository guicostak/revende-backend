package com.revende.backend.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.revende.backend.identity.adapter.persistence.RefreshTokenJpaRepository;
import com.revende.backend.identity.adapter.persistence.UserJpaRepository;
import com.revende.backend.identity.entity.RefreshToken;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Sessão de ponta a ponta: manter conectado, sair, limite de tentativas e senha em bytes. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class SessionEndToEndTest {

    private static final String SENHA = "senha-certa-123";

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
    private UserJpaRepository users;

    @Autowired
    private RefreshTokenJpaRepository refreshTokens;

    private void cadastrar(String email) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"" + email + "\",\"password\":\"" + SENHA + "\"}"))
                .andExpect(status().isCreated());
    }

    private ResultActions entrar(String email, String senha, String rememberMe, String ip) throws Exception {
        String extra = rememberMe == null ? "" : ",\"rememberMe\":" + rememberMe;
        return mockMvc.perform(post("/api/auth/login")
                .with(request -> {
                    request.setRemoteAddr(ip);
                    return request;
                })
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + senha + "\"" + extra + "}"));
    }

    private String refreshDe(ResultActions resposta) throws Exception {
        return resposta.andReturn()
                .getResponse()
                .getContentAsString()
                .replaceAll(".*\"refreshToken\"\\s*:\\s*\"([^\"]+)\".*", "$1");
    }

    private RefreshToken ultimoTokenDe(String email) {
        Long userId = users.findByEmail(email).orElseThrow().getId();
        return refreshTokens.findAll().stream()
                .filter(token -> token.getUserId().equals(userId))
                .max(Comparator.comparing(RefreshToken::getId))
                .orElseThrow();
    }

    private ResultActions renovar(String refreshToken) throws Exception {
        return mockMvc.perform(post("/api/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refreshToken + "\"}"));
    }

    @Test
    void shouldKeepRememberMeSessionFor30DaysAndThroughRenewals() throws Exception {
        cadastrar("manter@exemplo.com");

        String refresh = refreshDe(
                entrar("manter@exemplo.com", SENHA, "true", "203.0.113.1").andExpect(status().isOk()));
        RefreshToken marcado = ultimoTokenDe("manter@exemplo.com");
        assertThat(marcado.isPersistent()).isTrue();
        assertThat(marcado.getExpiresAt())
                .isCloseTo(Instant.now().plus(30, ChronoUnit.DAYS), within(1, ChronoUnit.MINUTES));

        // A renovação herda a escolha do login.
        renovar(refresh).andExpect(status().isOk());
        assertThat(ultimoTokenDe("manter@exemplo.com").isPersistent()).isTrue();
    }

    @Test
    void shouldLastOneDayWithoutRememberMe() throws Exception {
        cadastrar("sem-manter@exemplo.com");
        // Recém-cadastrada: não escolheu nada, vale o padrão desmarcado.
        assertThat(ultimoTokenDe("sem-manter@exemplo.com").isPersistent()).isFalse();

        String refresh = refreshDe(
                entrar("sem-manter@exemplo.com", SENHA, null, "203.0.113.2").andExpect(status().isOk()));
        RefreshToken desmarcado = ultimoTokenDe("sem-manter@exemplo.com");
        assertThat(desmarcado.isPersistent()).isFalse();
        assertThat(desmarcado.getExpiresAt())
                .isCloseTo(Instant.now().plus(1, ChronoUnit.DAYS), within(1, ChronoUnit.MINUTES));

        renovar(refresh).andExpect(status().isOk());
        assertThat(ultimoTokenDe("sem-manter@exemplo.com").isPersistent()).isFalse();
    }

    @Test
    void shouldStopRenewingAfterLogout() throws Exception {
        cadastrar("sair@exemplo.com");
        String refresh = refreshDe(
                entrar("sair@exemplo.com", SENHA, "true", "203.0.113.3").andExpect(status().isOk()));
        String corpo = "{\"refreshToken\":\"" + refresh + "\"}";

        mockMvc.perform(post("/api/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isNoContent());
        renovar(refresh).andExpect(status().isUnauthorized());

        // Sair de novo, ou com token desconhecido, não é erro: a sessão já está encerrada.
        mockMvc.perform(post("/api/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"inventado\"}"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldBlockTheSixthAttemptAfterFiveWrongPasswordsFromTheSamePlace() throws Exception {
        cadastrar("alvo@exemplo.com");
        for (int i = 0; i < 5; i++) {
            entrar("alvo@exemplo.com", "chute-" + i, null, "198.51.100.9").andExpect(status().isUnauthorized());
        }

        entrar("alvo@exemplo.com", SENHA, null, "198.51.100.9")
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.message").value("Muitas tentativas de entrar. Tente novamente mais tarde."));

        // A dona da conta, de outro lugar, entra normalmente.
        entrar("alvo@exemplo.com", SENHA, null, "203.0.113.50").andExpect(status().isOk());
    }

    @Test
    void shouldRefuseAPasswordLongerThan72BytesEvenWithFewerCharacters() throws Exception {
        // 37 caracteres, 73 bytes: o BCrypt ignoraria o que passa de 72.
        String senha = "é".repeat(36) + "A";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"bytes@exemplo.com\",\"password\":\"" + senha + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.password").value(org.hamcrest.Matchers.containsString("longa demais")));

        // 36 letras acentuadas são exatamente 72 bytes: ainda cabe.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"bytes@exemplo.com\",\"password\":\"" + "é".repeat(36)
                                + "\"}"))
                .andExpect(status().isCreated());
    }
}

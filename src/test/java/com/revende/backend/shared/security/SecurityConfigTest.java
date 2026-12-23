package com.revende.backend.shared.security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.revende.backend.catalog.application.port.ConsultarParceirosUseCase;
import com.revende.backend.catalog.application.port.CreateEventUseCase;
import com.revende.backend.catalog.application.port.GetEventUseCase;
import com.revende.backend.catalog.application.port.ListEventsUseCase;
import com.revende.backend.catalog.application.port.ListarCategoriasUseCase;
import com.revende.backend.catalog.application.port.ListarTiposDeIngressoUseCase;
import com.revende.backend.identity.application.port.ConfirmEmailUseCase;
import com.revende.backend.identity.application.port.GetMyAccountUseCase;
import com.revende.backend.identity.application.port.LoginUseCase;
import com.revende.backend.identity.application.port.LogoutUseCase;
import com.revende.backend.identity.application.port.RefreshSessionUseCase;
import com.revende.backend.identity.application.port.RegisterUserUseCase;
import com.revende.backend.identity.application.port.RequestEmailConfirmationUseCase;
import com.revende.backend.identity.application.port.RequestPasswordResetUseCase;
import com.revende.backend.identity.application.port.ResetPasswordUseCase;
import com.revende.backend.marketplace.application.port.CancelListingUseCase;
import com.revende.backend.marketplace.application.port.GetListingUseCase;
import com.revende.backend.marketplace.application.port.ListActiveListingsUseCase;
import com.revende.backend.marketplace.application.port.ListListingCitiesUseCase;
import com.revende.backend.marketplace.application.port.ListMyListingsUseCase;
import com.revende.backend.marketplace.application.port.MarkListingSoldUseCase;
import com.revende.backend.marketplace.application.port.PublishListingUseCase;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest
@Import(SecurityConfig.class)
@TestPropertySource(
        properties = {
            "revende.cors.allowed-origins=https://revende.net",
            // O filtro JWT deriva a chave na construção: sem segredo, o contexto nem sobe.
            "revende.jwt.secret=segredo-de-teste-com-mais-de-32-bytes-para-hs256",
            "revende.jwt.expiration-ms=3600000",
            "revende.jwt.refresh-expiration-ms=604800000"
        })
class SecurityConfigTest {

    private static final String ALLOWED_ORIGIN = "https://revende.net";
    private static final String FOREIGN_ORIGIN = "https://site-de-terceiro.example";

    @Autowired
    private MockMvc mockMvc;

    // O slice carrega todos os controllers, e cada um depende dos seus casos de uso. Este
    // teste é sobre a cadeia de segurança — os mocks existem só para o contexto subir.
    @MockBean
    private RegisterUserUseCase registerUser;

    @MockBean
    private LoginUseCase login;

    @MockBean
    private RefreshSessionUseCase refreshSession;

    @MockBean
    private LogoutUseCase logout;

    @MockBean
    private ConfirmEmailUseCase confirmEmail;

    @MockBean
    private GetMyAccountUseCase getMyAccount;

    @MockBean
    private RequestEmailConfirmationUseCase requestEmailConfirmation;

    @MockBean
    private RequestPasswordResetUseCase requestPasswordReset;

    @MockBean
    private ResetPasswordUseCase resetPassword;

    @MockBean
    private ListEventsUseCase listEvents;

    @MockBean
    private ListarCategoriasUseCase listarCategorias;

    @MockBean
    private ConsultarParceirosUseCase consultarParceiros;

    @MockBean
    private GetEventUseCase getEvent;

    @MockBean
    private CreateEventUseCase createEvent;

    @MockBean
    private ListActiveListingsUseCase listActiveListings;

    @MockBean
    private GetListingUseCase getListing;

    @MockBean
    private ListMyListingsUseCase listMyListings;

    @MockBean
    private ListListingCitiesUseCase listListingCities;

    @MockBean
    private PublishListingUseCase publishListing;

    @MockBean
    private MarkListingSoldUseCase markListingSold;

    @MockBean
    private CancelListingUseCase cancelListing;

    @MockBean
    private ListarTiposDeIngressoUseCase tiposDeIngresso;

    // O filtro JWT depende do cache. Mockado e sem stub, ele devolve Optional vazio para
    // qualquer id — ou seja, nenhuma requisição fica autenticada, que é exatamente o
    // cenário que este teste quer: provar que rota protegida responde 401 sem token.
    @MockBean
    private ActiveUserCache activeUserCache;

    @Test
    void shouldNotChallengeWithHttpBasicOnProtectedRoute() throws Exception {
        mockMvc.perform(get("/api/listings/me"))
                .andExpect(status().isUnauthorized())
                // O header de desafio é o que faz o navegador abrir caixa de login nativa.
                .andExpect(header().doesNotExist("WWW-Authenticate"));
    }

    @Test
    void shouldServeTheShowcaseWithoutToken() throws Exception {
        when(listListingCities.listCities()).thenReturn(List.of("Recife"));

        mockMvc.perform(get("/api/listings/cities")).andExpect(status().isOk());
    }

    @Test
    void shouldServeCategoriesWithoutToken() throws Exception {
        when(listarCategorias.listarTodas()).thenReturn(List.of());

        mockMvc.perform(get("/api/categorias")).andExpect(status().isOk());
    }

    @Test
    void shouldServePartnersWithoutToken() throws Exception {
        when(consultarParceiros.listarDisponiveisParaRevenda()).thenReturn(List.of());

        mockMvc.perform(get("/api/parceiros")).andExpect(status().isOk());
    }

    // Quem ainda não entrou já vê, no anúncio, que tipos o evento vende.
    @Test
    void shouldServeTheTicketTypesOfAnEventWithoutToken() throws Exception {
        when(tiposDeIngresso.doEvento(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/events/1/tipos-de-ingresso")).andExpect(status().isOk());
    }

    @Test
    void shouldRequireTokenForEveryWriteOnTheShowcase() throws Exception {
        mockMvc.perform(post("/api/listings")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/events")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/listings/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldNotRequireAuthenticationOnAuthRoutes() throws Exception {
        // `/api/auth/login` existe, mas só em POST. O 405 é a prova que interessa aqui:
        // a requisição atravessou a cadeia de segurança e chegou ao controller, que a
        // recusou pelo método. Se a cadeia estivesse barrando, viria 401 antes disso.
        mockMvc.perform(get("/api/auth/login")).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void shouldNotRequireAuthenticationOnHealthProbe() throws Exception {
        // O actuator não entra no slice do @WebMvcTest, então não há handler para a rota.
        // 404 em vez de 401 é o que se quer provar: a cadeia liberou a sonda.
        mockMvc.perform(get("/actuator/health")).andExpect(status().isNotFound());
    }

    @Test
    void shouldAcceptPreflightFromAllowedOrigin() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", ALLOWED_ORIGIN)
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", ALLOWED_ORIGIN));
    }

    @Test
    void shouldRejectPreflightFromForeignOrigin() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", FOREIGN_ORIGIN)
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}

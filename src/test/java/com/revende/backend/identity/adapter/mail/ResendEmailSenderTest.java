package com.revende.backend.identity.adapter.mail;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class ResendEmailSenderTest {

    private static final EmailMessage MENSAGEM =
            new EmailMessage("ana@exemplo.com", "Confirme seu e-mail na Revende", "Olá, Ana.");

    @Test
    void shouldPostTheEmailToResendWithTheKey() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
        servidor.expect(requestTo("https://api.resend.com/emails"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer re_teste"))
                .andExpect(content()
                        .json(
                                """
                        {"from":"Revende <nao-responda@revende.net>","to":["ana@exemplo.com"],
                         "subject":"Confirme seu e-mail na Revende","text":"Olá, Ana."}
                        """,
                                true))
                .andRespond(withSuccess("{\"id\":\"abc\"}", MediaType.APPLICATION_JSON));

        new ResendEmailSender(builder, "re_teste", "Revende <nao-responda@revende.net>").send(MENSAGEM);

        servidor.verify();
    }

    @Test
    void shouldSwallowAFailureBecauseTheAnswerWasAlreadyGiven() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
        servidor.expect(requestTo("https://api.resend.com/emails")).andRespond(withServerError());

        ResendEmailSender sender = new ResendEmailSender(builder, "re_teste", "Revende <nao-responda@revende.net>");

        Assertions.assertThatCode(() -> sender.send(MENSAGEM)).doesNotThrowAnyException();
        servidor.verify();
    }
}

package com.revende.backend.identity.adapter.mail;

import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/** Envio pela API do Resend (POST /emails), por HTTPS. */
@Slf4j
public class ResendEmailSender implements EmailSender {

    static final String BASE_URL = "https://api.resend.com";

    private final RestClient client;
    private final String from;

    public ResendEmailSender(RestClient.Builder builder, String apiKey, String from) {
        this.client = builder.baseUrl(BASE_URL)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
        this.from = from;
    }

    @Override
    public void send(EmailMessage message) {
        try {
            client.post()
                    .uri("/emails")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "from", from,
                            "to", List.of(message.to()),
                            "subject", message.subject(),
                            "text", message.text()))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            // Só o status: o corpo da resposta pode repetir o destinatário.
            log.error("O Resend recusou o e-mail: HTTP {}", e.getStatusCode().value());
        } catch (RestClientException e) {
            log.error("Falha ao falar com o Resend: {}", e.getClass().getSimpleName());
        }
    }
}

package com.revende.backend.catalog.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** O evento só aceita anúncio quando o ingresso tem onde trocar de titular. */
class EventAceitaAnuncioTest {

    private static Parceiro parceiro(ModoDeTransferencia modo, SituacaoDoParceiro situacao) {
        return Parceiro.builder()
                .id(1L)
                .slug("sympla")
                .nome("Sympla")
                .siteUrl("https://www.sympla.com.br")
                .modoDeTransferencia(modo)
                .situacao(situacao)
                .build();
    }

    private static Event evento(Long parceiroId, Boolean transferenciaPermitida) {
        return Event.builder()
                .parceiroId(parceiroId)
                .transferenciaPermitida(transferenciaPermitida)
                .build();
    }

    private static final Parceiro ATIVO = parceiro(ModoDeTransferencia.NA_PLATAFORMA, SituacaoDoParceiro.ATIVO);

    @Test
    void shouldAcceptWhenThePlatformIsActiveAndTheOrganizerDoesNotForbid() {
        assertThat(evento(1L, null).aceitaAnuncio(ATIVO)).isTrue();
        assertThat(evento(1L, true).aceitaAnuncio(ATIVO)).isTrue();
        assertThat(evento(1L, null).aceitaAnuncio(parceiro(ModoDeTransferencia.API, SituacaoDoParceiro.ATIVO)))
                .isTrue();
    }

    @Test
    void shouldRefuseWithoutAPlatformOrWithAnotherOne() {
        assertThat(evento(null, null).aceitaAnuncio(null)).isFalse();
        assertThat(evento(2L, null).aceitaAnuncio(ATIVO)).isFalse();
    }

    @Test
    void shouldRefuseWhenThePlatformIsSuspendedOrDoesNotAllowTransfer() {
        assertThat(evento(1L, null)
                        .aceitaAnuncio(parceiro(ModoDeTransferencia.NA_PLATAFORMA, SituacaoDoParceiro.SUSPENSO)))
                .isFalse();
        assertThat(evento(1L, null).aceitaAnuncio(parceiro(ModoDeTransferencia.NAO_PERMITE, SituacaoDoParceiro.ATIVO)))
                .isFalse();
    }

    @Test
    void shouldRefuseWhenTheOrganizerForbidsTheTransfer() {
        assertThat(evento(1L, false).aceitaAnuncio(ATIVO)).isFalse();
    }
}

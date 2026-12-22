package com.revende.backend.marketplace.application.port;

import java.time.Instant;

/**
 * @param aceitaAnuncio falso quando o evento não tem parceiro que aceite revenda, ou quando o
 *     organizador proíbe a troca de titular — ver [[Parceiros e transferência do ingresso]]
 */
public record EventoParaAnunciar(Instant inicio, boolean aceitaAnuncio) {}

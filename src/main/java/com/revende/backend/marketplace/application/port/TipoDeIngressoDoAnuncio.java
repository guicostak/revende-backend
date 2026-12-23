package com.revende.backend.marketplace.application.port;

/**
 * O tipo de ingresso do anúncio, como a vitrine mostra: cópia de leitura do catálogo.
 *
 * @param meiaEntrada quem usa precisa comprovar o direito na entrada — quem compra precisa saber
 */
public record TipoDeIngressoDoAnuncio(Long id, String nome, boolean meiaEntrada) {}

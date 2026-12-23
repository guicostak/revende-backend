package com.revende.backend.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Plataforma que emitiu o ingresso original. Dado de referência, como {@link Categoria}:
 * nasce na migração e não tem caso de uso de escrita. Ver [[Parceiros e transferência do ingresso]].
 *
 * <p>Prazo, dados do novo titular e instruções ainda não são mapeados: só entram quando
 * alguma tela os usar.
 */
@Entity
@Table(name = "parceiros")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Parceiro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String slug;

    @Column(nullable = false, unique = true, length = 60)
    private String nome;

    @Column(name = "site_url", nullable = false, length = 200)
    private String siteUrl;

    /** Caminho no front (`/img/parceiros/sympla.svg`) ou URL absoluta. Nulo: a tela mostra a inicial. */
    @Column(name = "logo_url", length = 300)
    private String logoUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "modo_de_transferencia", nullable = false, length = 20)
    private ModoDeTransferencia modoDeTransferencia;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SituacaoDoParceiro situacao;

    /** Ativo e com troca de titular possível: sem isso, a garantia não tem como conferir a entrega. */
    public boolean aceitaRevenda() {
        return situacao == SituacaoDoParceiro.ATIVO && modoDeTransferencia != ModoDeTransferencia.NAO_PERMITE;
    }
}

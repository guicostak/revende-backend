package com.revende.backend.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * Um dos ingressos que o evento vende: "Pista", "Pista Premium — Meia-entrada", "Camarote".
 * A lista é do evento, e quem anuncia escolhe dela. Ver [[Tipo de Ingresso]].
 */
@Entity
@Table(name = "tipos_de_ingresso")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TipoDeIngresso {

    /** Os dois que a lei garante em evento cultural e esportivo — o padrão de evento novo. */
    public static final String INTEIRA = "Inteira";

    public static final String MEIA_ENTRADA = "Meia-entrada";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(nullable = false, length = 80)
    private String nome;

    /** Quem usa o ingresso precisa comprovar o direito à meia-entrada na entrada (Lei 12.933/2013). */
    @Column(name = "meia_entrada", nullable = false)
    private boolean meiaEntrada;

    @Column(nullable = false)
    private int ordem;
}

package com.revende.backend.catalog.adapter.persistence;

import com.revende.backend.catalog.application.port.EventFilter;
import com.revende.backend.catalog.entity.Event;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Eventos que ainda não começaram, filtrados por cidade e por palavras. Cada palavra é uma
 * condição própria, em qualquer ordem: "sao paulo allianz" acha o show no Allianz Parque. É o
 * que deixa o Postgres combinar o índice de trigramas da coluna `busca` (V14) palavra a palavra
 * — um `LIKE ALL (array)` acharia o mesmo, mas lendo a tabela inteira.
 *
 * <p>SQL montado aqui, e não em `@Query`, porque o número de condições muda com a busca. Só a
 * estrutura varia; todo valor vai como parâmetro.
 */
@Component
@RequiredArgsConstructor
class EventSearch {

    /** Mais que isso é frase, não busca: as palavras além do limite ficam de fora. */
    static final int MAX_PALAVRAS = 5;

    private final EntityManager entityManager;

    List<Event> page(Instant after, EventFilter filter, int page, int size) {
        Where where = where(after, filter);
        Query query = entityManager.createNativeQuery(
                "SELECT e.* FROM events e WHERE " + where.sql() + " ORDER BY e.starts_at, e.id", Event.class);
        where.bind(query);
        query.setFirstResult(page * size);
        query.setMaxResults(size);
        @SuppressWarnings("unchecked")
        List<Event> events = query.getResultList();
        return events;
    }

    long count(Instant after, EventFilter filter) {
        Where where = where(after, filter);
        Query query = entityManager.createNativeQuery("SELECT count(*) FROM events e WHERE " + where.sql());
        where.bind(query);
        return ((Number) query.getSingleResult()).longValue();
    }

    private static Where where(Instant after, EventFilter filter) {
        StringBuilder sql = new StringBuilder("e.starts_at > ?1");
        List<Object> params = new ArrayList<>(List.of(after));
        if (filter.city() != null && !filter.city().isBlank()) {
            params.add(filter.city());
            sql.append(" AND lower(e.city) = lower(?").append(params.size()).append(')');
        }
        for (String padrao : padroesDaBusca(filter.busca())) {
            params.add(padrao);
            sql.append(" AND e.busca LIKE lower(sem_acento(?")
                    .append(params.size())
                    .append("))");
        }
        return new Where(sql.toString(), params);
    }

    /**
     * "Vento  allianz" vira {@code ["%Vento%", "%allianz%"]}: uma condição por palavra. `%`, `_`
     * e `\` digitados valem como texto, não como curinga. Acento e caixa saem no banco, pela
     * mesma função que montou a coluna.
     */
    static List<String> padroesDaBusca(String busca) {
        if (busca == null || busca.isBlank()) {
            return List.of();
        }
        return Arrays.stream(busca.trim().split("\\s+"))
                .distinct()
                .limit(MAX_PALAVRAS)
                .map(palavra ->
                        palavra.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_"))
                .map(palavra -> "%" + palavra + "%")
                .toList();
    }

    private record Where(String sql, List<Object> params) {
        void bind(Query query) {
            for (int i = 0; i < params.size(); i++) {
                query.setParameter(i + 1, params.get(i));
            }
        }
    }
}

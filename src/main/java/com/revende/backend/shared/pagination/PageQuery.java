package com.revende.backend.shared.pagination;

/**
 * Página pedida pelo cliente, já dentro dos limites. Quem chama não escolhe ordenação:
 * cada consulta tem a sua, explícita e determinística.
 */
public record PageQuery(int page, int size) {

    public static final int DEFAULT_SIZE = 24;
    public static final int MAX_SIZE = 60;

    public PageQuery {
        page = Math.max(page, 0);
        size = size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
    }

    public static PageQuery of(Integer page, Integer size) {
        return new PageQuery(page == null ? 0 : page, size == null ? DEFAULT_SIZE : size);
    }
}

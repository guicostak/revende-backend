package com.revende.backend.catalog.adapter.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EventSearchTest {

    @Test
    void shouldTurnEachWordIntoItsOwnPattern() {
        assertThat(EventSearch.padroesDaBusca("  Vento   allianz ")).containsExactly("%Vento%", "%allianz%");
    }

    @Test
    void shouldTreatTypedWildcardsAsText() {
        assertThat(EventSearch.padroesDaBusca("100% a_b c\\d")).containsExactly("%100\\%%", "%a\\_b%", "%c\\\\d%");
    }

    @Test
    void shouldIgnoreRepeatedWordsAndCapTheirCount() {
        assertThat(EventSearch.padroesDaBusca("rock rock")).containsExactly("%rock%");
        assertThat(EventSearch.padroesDaBusca("a b c d e f g")).hasSize(EventSearch.MAX_PALAVRAS);
    }

    @Test
    void shouldNotFilterWithoutWords() {
        assertThat(EventSearch.padroesDaBusca(null)).isEmpty();
        assertThat(EventSearch.padroesDaBusca("   ")).isEmpty();
    }
}

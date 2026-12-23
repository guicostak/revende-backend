package com.revende.backend.identity.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UserPublicNameTest {

    private static String nomePublico(String nome) {
        return User.builder().name(nome).build().publicName();
    }

    @Test
    void shouldShowFirstNameAndInitialOfTheLastOne() {
        assertThat(nomePublico("Ana Souza")).isEqualTo("Ana S.");
        assertThat(nomePublico("Ana Maria de souza")).isEqualTo("Ana S.");
        assertThat(nomePublico("  Bia   Lima  ")).isEqualTo("Bia L.");
    }

    @Test
    void shouldShowTheOnlyNameAsItIs() {
        assertThat(nomePublico("Xuxa")).isEqualTo("Xuxa");
    }
}

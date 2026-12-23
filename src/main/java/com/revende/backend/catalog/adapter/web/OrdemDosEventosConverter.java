package com.revende.backend.catalog.adapter.web;

import com.revende.backend.catalog.application.port.OrdemDosEventos;
import java.util.Locale;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * `?ordem=relevancia`, em minúsculas e sem acento, como o resto da URL. O conversor padrão do
 * Spring exigiria `RELEVANCIA`. Valor desconhecido vira 400 pelo tratamento de tipo inválido.
 */
@Component
class OrdemDosEventosConverter implements Converter<String, OrdemDosEventos> {

    @Override
    public OrdemDosEventos convert(String valor) {
        if (valor.isBlank()) {
            return null;
        }
        return OrdemDosEventos.valueOf(valor.trim().toUpperCase(Locale.ROOT));
    }
}

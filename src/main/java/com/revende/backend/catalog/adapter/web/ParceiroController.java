package com.revende.backend.catalog.adapter.web;

import com.revende.backend.catalog.adapter.web.dto.ParceiroResponse;
import com.revende.backend.catalog.application.port.ConsultarParceirosUseCase;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/parceiros")
@RequiredArgsConstructor
public class ParceiroController {

    // Como as categorias: a lista só muda por migração.
    private static final CacheControl CACHE =
            CacheControl.maxAge(Duration.ofHours(1)).cachePublic();

    private final ConsultarParceirosUseCase parceiros;

    /** Só os que aceitam revenda: é a lista que quem cria um evento pode escolher. */
    @GetMapping
    public ResponseEntity<List<ParceiroResponse>> listar() {
        List<ParceiroResponse> corpo = parceiros.listarDisponiveisParaRevenda().stream()
                .map(ParceiroResponse::from)
                .toList();
        return ResponseEntity.ok().cacheControl(CACHE).body(corpo);
    }
}

package com.revende.backend.catalog.adapter.web;

import com.revende.backend.catalog.adapter.web.dto.CategoriaResponse;
import com.revende.backend.catalog.application.port.ListarCategoriasUseCase;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    // A lista só muda por migração. Uma hora de cache poupa uma consulta por página
    // renderizada sem atrasar demais uma categoria nova.
    private static final CacheControl CACHE =
            CacheControl.maxAge(Duration.ofHours(1)).cachePublic();

    private final ListarCategoriasUseCase listarCategorias;

    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listar() {
        List<CategoriaResponse> corpo = listarCategorias.listarTodas().stream()
                .map(CategoriaResponse::from)
                .toList();
        return ResponseEntity.ok().cacheControl(CACHE).body(corpo);
    }
}

package com.revende.backend.catalog.application.service;

import com.revende.backend.catalog.application.port.CategoriaRepositoryPort;
import com.revende.backend.catalog.application.port.ListarCategoriasUseCase;
import com.revende.backend.catalog.entity.Categoria;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ListarCategoriasService implements ListarCategoriasUseCase {

    private final CategoriaRepositoryPort categorias;

    @Override
    @Transactional(readOnly = true)
    public List<Categoria> listarTodas() {
        return categorias.buscarTodasEmOrdemDeExibicao();
    }
}

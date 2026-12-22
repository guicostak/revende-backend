package com.revende.backend.catalog.application.port;

import com.revende.backend.catalog.entity.Categoria;
import java.util.List;

public interface ListarCategoriasUseCase {

    List<Categoria> listarTodas();
}

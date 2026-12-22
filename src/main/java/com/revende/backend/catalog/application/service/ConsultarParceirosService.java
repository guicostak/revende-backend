package com.revende.backend.catalog.application.service;

import com.revende.backend.catalog.application.port.ConsultarParceirosUseCase;
import com.revende.backend.catalog.application.port.ParceiroRepositoryPort;
import com.revende.backend.catalog.entity.Parceiro;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarParceirosService implements ConsultarParceirosUseCase {

    private final ParceiroRepositoryPort parceiros;

    @Override
    @Transactional(readOnly = true)
    public List<Parceiro> listarDisponiveisParaRevenda() {
        return parceiros.buscarTodos().stream().filter(Parceiro::aceitaRevenda).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Parceiro> buscarTodosPorId() {
        return parceiros.buscarTodos().stream().collect(Collectors.toMap(Parceiro::getId, Function.identity()));
    }
}

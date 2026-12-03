package com.ipn.mx.minimusic.bitacora.service;

import com.ipn.mx.minimusic.bitacora.domain.LogEstado;
import com.ipn.mx.minimusic.bitacora.repository.LogEstadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

/**
 * Calcula el estado actual de los demos a partir de la bitacora (logs_estado es la unica fuente
 * de verdad; la tabla demo no guarda su estado, segun la normalizacion 3FN del primer avance).
 */
@Service
public class EstadoActualService {

    /** Ante dos registros con la misma fecha gana el de mayor id (el ultimo insertado). */
    private static final BinaryOperator<LogEstado> MAS_RECIENTE = (a, b) ->
            Comparator.comparing(LogEstado::getFechaCambio).thenComparing(LogEstado::getIdLog).compare(a, b) >= 0 ? a : b;

    private final LogEstadoRepository repository;

    public EstadoActualService(LogEstadoRepository repository) {
        this.repository = repository;
    }

    /** Mapa idDemo -> registro mas reciente. */
    @Transactional(readOnly = true)
    public Map<Integer, LogEstado> deTodos() {
        return repository.ultimosDeCadaDemo().stream()
                .collect(Collectors.toMap(l -> l.getDemo().getIdDemo(), l -> l, MAS_RECIENTE));
    }

    @Transactional(readOnly = true)
    public Optional<LogEstado> deDemo(Integer idDemo) {
        return repository.ultimoDelDemo(idDemo).stream().findFirst();
    }

    /** Nombre del estado actual del demo, o null si no tiene registros. */
    @Transactional(readOnly = true)
    public String nombreDe(Integer idDemo) {
        return deDemo(idDemo).map(l -> l.getEstado().getNombreEstado()).orElse(null);
    }
}

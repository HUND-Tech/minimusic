package com.ipn.mx.minimusic.bitacora.dto;

import com.ipn.mx.minimusic.bitacora.domain.LogEstado;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Registro de la bitacora de estados.
 */
@Schema(description = "Cambio de estado de un demo")
public record LogEstadoDTO(
        @Schema(example = "3") Integer idLog,
        LocalDateTime fechaCambio,
        @Schema(example = "Excelente produccion, se aprueba") String observaciones,
        @Schema(example = "1") Integer idDemo,
        @Schema(example = "Luz de Neon") String demo,
        @Schema(example = "4") Integer idPersona,
        @Schema(example = "Diego Marroquin Alva") String responsable,
        @Schema(example = "3") Integer idEstado,
        @Schema(example = "Aprobado") String estado) {

    public static LogEstadoDTO of(LogEstado l) {
        return new LogEstadoDTO(l.getIdLog(), l.getFechaCambio(), l.getObservaciones(),
                l.getDemo().getIdDemo(), l.getDemo().getNombreDemo(),
                l.getPersona().getIdPersona(), l.getPersona().getNombreCompleto(),
                l.getEstado().getIdEstado(), l.getEstado().getNombreEstado());
    }
}

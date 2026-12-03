package com.ipn.mx.minimusic.bitacora.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Cambio de estado de un demo realizado por un evaluador o administrador.
 */
public record LogEstadoRequest(
        @Schema(example = "1") @NotNull(message = "es obligatorio") Integer idDemo,
        @Schema(example = "4", description = "Evaluador o administrador que hace el cambio")
        @NotNull(message = "es obligatorio") Integer idPersona,
        @Schema(example = "3", description = "1 Pendiente, 2 En revision, 3 Aprobado, 4 Rechazado")
        @NotNull(message = "es obligatorio") Integer idEstado,
        @Schema(example = "Excelente produccion, se aprueba") @Size(max = 500) String observaciones) {
}

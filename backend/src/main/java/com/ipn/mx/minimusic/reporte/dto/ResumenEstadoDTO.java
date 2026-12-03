package com.ipn.mx.minimusic.reporte.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Cuantos demos hay en un estado.
 */
@Schema(description = "Conteo de demos por estado actual")
public record ResumenEstadoDTO(
        @Schema(example = "Aprobado") String estado,
        @Schema(example = "2") long total,
        @Schema(example = "40.0", description = "Porcentaje sobre el total de demos") double porcentaje) {
}

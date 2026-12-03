package com.ipn.mx.minimusic.reporte.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Estado global de todos los demos.
 */
@Schema(description = "Reporte del estado global de los demos")
public record ReporteGlobalDTO(
        @Schema(example = "5") long totalDemos,
        @Schema(example = "3") long totalArtistas,
        List<ResumenEstadoDTO> porEstado,
        LocalDateTime generado) {
}

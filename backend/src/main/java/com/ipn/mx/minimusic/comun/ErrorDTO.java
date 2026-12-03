package com.ipn.mx.minimusic.comun;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Cuerpo JSON que devuelve el API cuando una peticion falla.
 */
@Schema(description = "Respuesta de error del API")
public record ErrorDTO(
        @Schema(example = "404") int status,
        @Schema(example = "Not Found") String error,
        @Schema(example = "Demo con id 99 no existe") String mensaje,
        @Schema(description = "Detalle por campo cuando falla la validacion") List<String> detalles,
        LocalDateTime fecha) {

    public static ErrorDTO of(int status, String error, String mensaje, List<String> detalles) {
        return new ErrorDTO(status, error, mensaje, detalles, LocalDateTime.now());
    }
}

package com.ipn.mx.minimusic.contrato.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Registro manual de un contrato (por ejemplo, uno elaborado fuera del sistema).
 * Para generarlo automaticamente usa POST /api/contratos/generar/{idDemo}.
 */
public record ContratoRequest(
        @Schema(example = "/api/archivos/12") @NotBlank(message = "es obligatoria") @Size(max = 255) String urlContratoG,
        @Schema(example = "/api/archivos/15") @Size(max = 255) String urlContratoF,
        @Schema(example = "1") @NotNull(message = "es obligatorio") Integer idDemo) {
}

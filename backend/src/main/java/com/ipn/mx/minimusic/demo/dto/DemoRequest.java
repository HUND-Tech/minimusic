package com.ipn.mx.minimusic.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Datos de un demo en JSON. dirLink suele ser la url que devuelve POST /api/archivos.
 * Para subir el audio y la portada en la misma peticion usa POST /api/demos/subir.
 */
public record DemoRequest(
        @Schema(example = "Luz de Neon") @NotBlank(message = "es obligatorio") @Size(max = 150) String nombreDemo,
        @Schema(example = "Neon EP") @Size(max = 150) String album,
        @JsonProperty("nPista") @Schema(example = "1") @Positive(message = "debe ser mayor que 0") @Max(255) Short nPista,
        @JsonProperty("nDisco") @Schema(example = "1") @Positive(message = "debe ser mayor que 0") @Max(255) Short nDisco,
        @Schema(example = "2026") @NotNull(message = "es obligatorio") @Min(1900) @Max(2100) Short anio,
        @Schema(example = "2026-05-01", description = "Si se omite se usa la fecha de hoy") LocalDate fechaSubida,
        @Schema(example = "120") @Positive(message = "debe ser mayor que 0") @Max(400) Short bpm,
        @Schema(example = "/api/archivos/7") @NotBlank(message = "es obligatorio") @Size(max = 255) String dirLink,
        @Schema(example = "/api/archivos/8") @Size(max = 255) String portadaLink,
        @Schema(example = "true") Boolean compartir,
        @Schema(example = "1") @NotNull(message = "es obligatorio") Integer idGenero,
        @Schema(example = "1", description = "Id del artista") @NotNull(message = "es obligatorio") Integer idPersona) {
}

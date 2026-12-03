package com.ipn.mx.minimusic.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Campos de texto del formulario multipart de POST /api/demos/subir (los archivos van aparte).
 */
public record DemoFormulario(
        @Schema(example = "Luz de Neon") @NotBlank(message = "es obligatorio") @Size(max = 150) String nombreDemo,
        @Schema(example = "Neon EP") @Size(max = 150) String album,
        @Schema(example = "1") @Positive(message = "debe ser mayor que 0") @Max(255) Short nPista,
        @Schema(example = "1") @Positive(message = "debe ser mayor que 0") @Max(255) Short nDisco,
        @Schema(example = "2026") @NotNull(message = "es obligatorio") @Min(1900) @Max(2100) Short anio,
        @Schema(example = "2026-05-01") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaSubida,
        @Schema(example = "120") @Positive(message = "debe ser mayor que 0") @Max(400) Short bpm,
        @Schema(example = "true") Boolean compartir,
        @Schema(example = "1") @NotNull(message = "es obligatorio") Integer idGenero,
        @Schema(example = "1", description = "Id del artista") @NotNull(message = "es obligatorio") Integer idPersona) {

    public DemoRequest conArchivos(String dirLink, String portadaLink) {
        return new DemoRequest(nombreDemo, album, nPista, nDisco, anio, fechaSubida, bpm, dirLink, portadaLink,
                compartir, idGenero, idPersona);
    }
}

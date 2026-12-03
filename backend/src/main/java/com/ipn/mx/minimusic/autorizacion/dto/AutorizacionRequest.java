package com.ipn.mx.minimusic.autorizacion.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

/**
 * El artista acepta (true) o rechaza (false) la propuesta del sello sobre su demo.
 */
public record AutorizacionRequest(
        @Schema(example = "1") @NotNull(message = "es obligatorio") Integer idDemo,
        @Schema(example = "1", description = "Debe ser el artista del demo") @NotNull(message = "es obligatorio") Integer idPersona,
        @Schema(example = "true") @NotNull(message = "es obligatorio") Boolean autorizado,
        @Schema(example = "2026-05-05", description = "Si se omite se usa la fecha de hoy")
        @PastOrPresent(message = "no puede ser futura") LocalDate fechaAutoriz) {
}

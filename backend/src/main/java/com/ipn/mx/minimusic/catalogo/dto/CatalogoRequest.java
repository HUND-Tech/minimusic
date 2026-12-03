package com.ipn.mx.minimusic.catalogo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o renombrar un elemento de catalogo.
 */
public record CatalogoRequest(
        @Schema(example = "Reggaeton")
        @NotBlank(message = "es obligatorio")
        @Size(max = 60, message = "admite maximo 60 caracteres")
        String nombre) {
}

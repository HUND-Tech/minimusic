package com.ipn.mx.minimusic.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Alta o cambio de una cuenta de acceso. En PUT el password es opcional (vacio = no cambia).
 */
public record LoginRequest(
        @Schema(example = "nuevo.artista")
        @NotBlank(message = "es obligatorio") @Size(min = 3, max = 60) String usuario,
        @Schema(example = "secreta123", description = "Contrasena en texto plano; se guarda su hash SHA-256")
        @Size(min = 6, max = 100, message = "debe tener entre 6 y 100 caracteres") String password,
        @Schema(example = "1") @NotNull(message = "es obligatorio") Integer idPersona) {
}

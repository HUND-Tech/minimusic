package com.ipn.mx.minimusic.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Usuario y contrasena para iniciar sesion.
 */
public record CredencialesDTO(
        @Schema(example = "admin.carlos") @NotBlank(message = "es obligatorio") String usuario,
        @Schema(example = "admin000") @NotBlank(message = "es obligatoria") String password) {
}

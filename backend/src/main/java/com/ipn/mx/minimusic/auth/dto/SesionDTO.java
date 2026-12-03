package com.ipn.mx.minimusic.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Datos de la persona que inicio sesion; el frontend los usa para mostrar las opciones de su rol.
 */
@Schema(description = "Sesion iniciada")
public record SesionDTO(
        @Schema(example = "6") Integer idPersona,
        @Schema(example = "admin.carlos") String usuario,
        @Schema(example = "Carlos Administrador Lopez") String nombre,
        @Schema(example = "admin.carlos@example.com") String email,
        @Schema(example = "3") Integer idRol,
        @Schema(example = "Administrador") String rol) {
}

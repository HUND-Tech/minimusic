package com.ipn.mx.minimusic.auth.dto;

import com.ipn.mx.minimusic.auth.domain.LoginSys;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Cuenta de acceso (sin la contrasena).
 */
@Schema(description = "Cuenta de acceso de una persona")
public record LoginDTO(
        @Schema(example = "1") Integer idLogin,
        @Schema(example = "nova.ray") String usuario,
        @Schema(example = "1") Integer idPersona,
        @Schema(example = "Nova Ray") String persona) {

    public static LoginDTO of(LoginSys l) {
        return new LoginDTO(l.getIdLogin(), l.getUsuario(), l.getPersona().getIdPersona(),
                l.getPersona().getNombreVisible());
    }
}

package com.ipn.mx.minimusic.persona.dto;

import com.ipn.mx.minimusic.persona.domain.Persona;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Persona con su rol y direccion.
 */
@Schema(description = "Persona registrada (artista o personal del sello)")
public record PersonaDTO(
        @Schema(example = "1") Integer idPersona,
        @Schema(example = "Renata") String nombre,
        @Schema(example = "Ibarra") String apellidoP,
        @Schema(example = "Solis") String apellidoM,
        @Schema(example = "Nova Ray") String nombreArts,
        @Schema(example = "nova.ray@example.com") String email,
        @Schema(example = "3312345678") String telefono,
        @Schema(example = "+52") String telCode,
        @Schema(example = "1") Integer idRol,
        @Schema(example = "Artista") String rol,
        DireccionDTO direccion) {

    public static PersonaDTO of(Persona p) {
        return new PersonaDTO(p.getIdPersona(), p.getNombre(), p.getApellidoP(), p.getApellidoM(), p.getNombreArts(),
                p.getEmail(), p.getTelefono(), p.getTelCode(), p.getRol().getIdRol(), p.getRol().getNombreRol(),
                p.getDireccion() == null ? null : DireccionDTO.of(p.getDireccion()));
    }
}

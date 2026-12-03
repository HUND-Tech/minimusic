package com.ipn.mx.minimusic.persona.dto;

import com.ipn.mx.minimusic.persona.domain.Direccion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Direccion de una persona. En las peticiones POST/PUT el campo idDir se ignora.
 */
@Schema(description = "Direccion postal")
public record DireccionDTO(
        @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1") Integer idDir,
        @Schema(example = "Av. Insurgentes Sur 1234")
        @NotBlank(message = "es obligatoria") @Size(max = 150) String lineaDireccion1,
        @Schema(example = "Piso 3") @Size(max = 150) String lineaDireccion2,
        @Schema(example = "06600") @NotBlank(message = "es obligatorio") @Size(max = 20) String codigoPostal,
        @Schema(example = "Ciudad de Mexico") @NotBlank(message = "es obligatoria") @Size(max = 100) String ciudadLocalidad,
        @Schema(example = "MX", description = "Codigo ISO 3166-1 alfa-2")
        @NotBlank(message = "es obligatorio")
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "debe tener 2 letras (ISO 3166-1)") String codigoPaisIso,
        @Schema(example = "Edificio azul") @Size(max = 255) String referencias) {

    public static DireccionDTO of(Direccion d) {
        return new DireccionDTO(d.getIdDir(), d.getLineaDireccion1(), d.getLineaDireccion2(), d.getCodigoPostal(),
                d.getCiudadLocalidad(), d.getCodigoPaisIso(), d.getReferencias());
    }

    /** Copia los datos de este DTO a la entidad (sin tocar el id). */
    public void copiarA(Direccion d) {
        d.setLineaDireccion1(lineaDireccion1.trim());
        d.setLineaDireccion2(vacioANulo(lineaDireccion2));
        d.setCodigoPostal(codigoPostal.trim());
        d.setCiudadLocalidad(ciudadLocalidad.trim());
        d.setCodigoPaisIso(codigoPaisIso.trim().toUpperCase());
        d.setReferencias(vacioANulo(referencias));
    }

    static String vacioANulo(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}

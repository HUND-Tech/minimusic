package com.ipn.mx.minimusic.persona.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

/**
 * Datos para registrar o actualizar una persona. Si se envia "direccion" se crea o actualiza
 * su direccion; si se envia "idDir" se vincula una direccion existente.
 */
public record PersonaRequest(
        @Schema(example = "Renata") @NotBlank(message = "es obligatorio") @Size(max = 80) String nombre,
        @Schema(example = "Ibarra") @NotBlank(message = "es obligatorio") @Size(max = 80) String apellidoP,
        @Schema(example = "Solis") @Size(max = 80) String apellidoM,
        @Schema(example = "Nova Ray") @Size(max = 100) String nombreArts,
        @Schema(example = "nova.ray@example.com")
        @NotBlank(message = "es obligatorio") @Email(message = "no es un correo valido") @Size(max = 120) String email,
        @Schema(example = "3312345678") @Pattern(regexp = "^[0-9 ]{0,20}$", message = "solo admite digitos") String telefono,
        @Schema(example = "+52") @Pattern(regexp = "^(\\+[0-9]{1,5})?$", message = "debe tener la forma +52") String telCode,
        @Schema(example = "1") @NotNull(message = "es obligatorio") Integer idRol,
        @Schema(description = "Id de una direccion existente (opcional)") Integer idDir,
        @Schema(description = "Direccion nueva o actualizada (opcional)") @Valid DireccionDTO direccion) {
}

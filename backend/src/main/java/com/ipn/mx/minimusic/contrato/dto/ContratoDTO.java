package com.ipn.mx.minimusic.contrato.dto;

import com.ipn.mx.minimusic.contrato.domain.Contrato;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Contrato con el demo y artista al que pertenece.
 */
@Schema(description = "Contrato de un demo aprobado")
public record ContratoDTO(
        @Schema(example = "1") Integer idContrato,
        @Schema(example = "/api/archivos/12") String urlContratoG,
        @Schema(example = "/api/archivos/15") String urlContratoF,
        @Schema(example = "1") Integer idDemo,
        @Schema(example = "Luz de Neon") String demo,
        @Schema(example = "Nova Ray") String artista,
        @Schema(example = "true") boolean firmado) {

    public static ContratoDTO of(Contrato c) {
        return new ContratoDTO(c.getIdContrato(), c.getUrlContratoG(), c.getUrlContratoF(),
                c.getDemo().getIdDemo(), c.getDemo().getNombreDemo(), c.getDemo().getArtista().getNombreVisible(),
                c.getUrlContratoF() != null);
    }
}

package com.ipn.mx.minimusic.autorizacion.dto;

import com.ipn.mx.minimusic.autorizacion.domain.ArtistApproved;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * Autorizacion del artista sobre su demo.
 */
@Schema(description = "Autorizacion del artista (tabla artist_approved)")
public record AutorizacionDTO(
        @Schema(example = "1") Integer idArtistAppr,
        @Schema(example = "2026-05-05") LocalDate fechaAutoriz,
        @Schema(example = "true") Boolean autorizado,
        @Schema(example = "1") Integer idDemo,
        @Schema(example = "Luz de Neon") String demo,
        @Schema(example = "1") Integer idPersona,
        @Schema(example = "Nova Ray") String artista) {

    public static AutorizacionDTO of(ArtistApproved a) {
        return new AutorizacionDTO(a.getIdArtistAppr(), a.getFechaAutoriz(), a.getAutorizado(),
                a.getDemo().getIdDemo(), a.getDemo().getNombreDemo(),
                a.getPersona().getIdPersona(), a.getPersona().getNombreVisible());
    }
}

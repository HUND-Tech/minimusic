package com.ipn.mx.minimusic.demo.dto;

import com.ipn.mx.minimusic.bitacora.domain.LogEstado;
import com.ipn.mx.minimusic.demo.domain.Demo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Demo con los nombres de su genero y artista y su estado actual (tomado de la bitacora).
 */
@Schema(description = "Demo musical")
public record DemoDTO(
        @Schema(example = "1") Integer idDemo,
        @Schema(example = "Luz de Neon") String nombreDemo,
        @Schema(example = "Neon EP") String album,
        @JsonProperty("nPista") @Schema(example = "1") Short nPista,
        @JsonProperty("nDisco") @Schema(example = "1") Short nDisco,
        @Schema(example = "2026") Short anio,
        @Schema(example = "2026-05-01") LocalDate fechaSubida,
        @Schema(example = "120") Short bpm,
        @Schema(example = "/api/archivos/7") String dirLink,
        @Schema(example = "/api/archivos/8") String portadaLink,
        @Schema(example = "true") Boolean compartir,
        @Schema(example = "1") Integer idGenero,
        @Schema(example = "Pop") String genero,
        @Schema(example = "1") Integer idPersona,
        @Schema(example = "Nova Ray") String artista,
        @Schema(example = "Aprobado") String estadoActual,
        LocalDateTime ultimaActualizacion) {

    public static DemoDTO of(Demo d, LogEstado ultimo) {
        return new DemoDTO(d.getIdDemo(), d.getNombreDemo(), d.getAlbum(), d.getNPista(), d.getNDisco(), d.getAnio(),
                d.getFechaSubida(), d.getBpm(), d.getDirLink(), d.getPortadaLink(), d.getCompartir(),
                d.getGenero().getIdGenero(), d.getGenero().getNombreGenero(),
                d.getArtista().getIdPersona(), d.getArtista().getNombreVisible(),
                ultimo == null ? null : ultimo.getEstado().getNombreEstado(),
                ultimo == null ? null : ultimo.getFechaCambio());
    }
}

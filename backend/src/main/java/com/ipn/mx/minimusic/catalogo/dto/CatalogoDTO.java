package com.ipn.mx.minimusic.catalogo.dto;

import com.ipn.mx.minimusic.catalogo.domain.Catalogo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Elemento de un catalogo (genero, rol o estado).
 */
@Schema(description = "Elemento de un catalogo")
public record CatalogoDTO(
        @Schema(example = "1") Integer id,
        @Schema(example = "Pop") String nombre) {

    public static CatalogoDTO of(Catalogo c) {
        return new CatalogoDTO(c.getId(), c.getNombre());
    }
}

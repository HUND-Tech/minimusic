package com.ipn.mx.minimusic.archivo.dto;

import com.ipn.mx.minimusic.archivo.domain.CategoriaArchivo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Datos de un archivo guardado (sin el contenido binario).
 */
@Schema(description = "Archivo guardado en el servidor")
public record ArchivoDTO(
        @Schema(example = "7") Integer idArchivo,
        @Schema(example = "luz_de_neon.mp3") String nombreOriginal,
        @Schema(example = "audio/mpeg") String tipoMime,
        @Schema(example = "4718592") Long tamanioBytes,
        CategoriaArchivo categoria,
        LocalDateTime fechaSubida,
        @Schema(example = "/api/archivos/7", description = "Ruta para reproducir o mostrar el archivo")
        String url) {

    public ArchivoDTO(Integer idArchivo, String nombreOriginal, String tipoMime, Long tamanioBytes,
                      CategoriaArchivo categoria, LocalDateTime fechaSubida) {
        this(idArchivo, nombreOriginal, tipoMime, tamanioBytes, categoria, fechaSubida, urlDe(idArchivo));
    }

    public static String urlDe(Integer idArchivo) {
        return "/api/archivos/" + idArchivo;
    }
}

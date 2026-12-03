package com.ipn.mx.minimusic.archivo.domain;

/**
 * Para que se usa un archivo; determina que formatos y tamanos se aceptan.
 */
public enum CategoriaArchivo {
    /** Pista de audio del demo (.mp3), hasta 20 MB. */
    AUDIO,
    /** Imagen de portada (.jpg, .png, .webp), hasta 5 MB. */
    PORTADA,
    /** Contrato en PDF (generado o firmado), hasta 10 MB. */
    CONTRATO,
    /** Cualquier otro documento, hasta 10 MB. */
    OTRO
}

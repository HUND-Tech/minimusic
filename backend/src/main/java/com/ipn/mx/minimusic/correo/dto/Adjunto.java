package com.ipn.mx.minimusic.correo.dto;

/**
 * Archivo adjunto de un correo ya cargado en memoria.
 */
public record Adjunto(String nombre, String tipoMime, byte[] datos) {
}

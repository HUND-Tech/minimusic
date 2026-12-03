package com.ipn.mx.minimusic.bitacora.service;

/**
 * Nombres de los estados del catalogo que tienen un significado especial en la logica del negocio.
 */
public final class Estados {

    public static final String PENDIENTE = "Pendiente";
    public static final String EN_REVISION = "En revision";
    public static final String APROBADO = "Aprobado";
    public static final String RECHAZADO = "Rechazado";

    /** Rol cuyos integrantes envian demos y no pueden evaluarlos. */
    public static final String ROL_ARTISTA = "Artista";

    private Estados() {
    }
}

package com.ipn.mx.minimusic.comun;

/**
 * Se lanza cuando una operacion viola una regla del negocio (por ejemplo, generar el contrato
 * de un demo que no esta aprobado). Se responde con HTTP 409.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}

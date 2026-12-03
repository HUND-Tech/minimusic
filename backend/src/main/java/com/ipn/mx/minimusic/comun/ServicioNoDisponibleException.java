package com.ipn.mx.minimusic.comun;

/**
 * Un servicio externo no esta configurado en el servidor (por ejemplo, el correo sin credenciales).
 * Se responde con HTTP 503.
 */
public class ServicioNoDisponibleException extends RuntimeException {

    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}

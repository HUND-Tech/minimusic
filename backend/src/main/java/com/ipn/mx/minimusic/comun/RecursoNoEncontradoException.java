package com.ipn.mx.minimusic.comun;

/**
 * Se lanza cuando un registro solicitado por su id no existe. Se responde con HTTP 404.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String recurso, Object id) {
        super(recurso + " con id " + id + " no existe");
    }

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}

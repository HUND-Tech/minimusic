package com.ipn.mx.minimusic.comun;

/**
 * Usuario o contrasena incorrectos en el inicio de sesion. Se responde con HTTP 401.
 */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Usuario o contrasena incorrectos");
    }
}

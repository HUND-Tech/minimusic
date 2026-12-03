package com.ipn.mx.minimusic.auth.service;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Calcula el hash SHA-256 (hexadecimal) de una contrasena, el mismo formato que usa el script SQL
 * (encode(sha256(...), 'hex') en PostgreSQL o SHA2(..., 256) en MySQL).
 */
@Component
public class PasswordHasher {

    public String hash(String password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no esta disponible", e);
        }
    }

    /** Comparacion en tiempo constante para no filtrar informacion por tiempos de respuesta. */
    public boolean coincide(String password, String hashGuardado) {
        return MessageDigest.isEqual(hash(password).getBytes(StandardCharsets.UTF_8),
                hashGuardado.toLowerCase().getBytes(StandardCharsets.UTF_8));
    }
}

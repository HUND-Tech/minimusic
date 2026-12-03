package com.ipn.mx.minimusic.catalogo.domain;

/**
 * Comportamiento comun de las tablas catalogo (id + nombre unico).
 */
public interface Catalogo {

    Integer getId();

    String getNombre();

    void setNombre(String nombre);
}

package com.ipn.mx.minimusic.catalogo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Catalogo de perfiles de usuario (Artista, Evaluador A&amp;R, Administrador).
 */
@Entity
@Table(name = "rol")
@Getter
@Setter
@NoArgsConstructor
public class Rol implements Catalogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Integer idRol;

    @Column(name = "nombre_rol", nullable = false, unique = true, length = 60)
    private String nombreRol;

    @Override
    public Integer getId() {
        return idRol;
    }

    @Override
    public String getNombre() {
        return nombreRol;
    }

    @Override
    public void setNombre(String nombre) {
        this.nombreRol = nombre;
    }
}

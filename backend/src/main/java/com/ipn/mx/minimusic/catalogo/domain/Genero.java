package com.ipn.mx.minimusic.catalogo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Catalogo de generos musicales (Pop, Rock, Hip-Hop...).
 */
@Entity
@Table(name = "genero")
@Getter
@Setter
@NoArgsConstructor
public class Genero implements Catalogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_genero")
    private Integer idGenero;

    @Column(name = "nombre_genero", nullable = false, unique = true, length = 60)
    private String nombreGenero;

    @Override
    public Integer getId() {
        return idGenero;
    }

    @Override
    public String getNombre() {
        return nombreGenero;
    }

    @Override
    public void setNombre(String nombre) {
        this.nombreGenero = nombre;
    }
}

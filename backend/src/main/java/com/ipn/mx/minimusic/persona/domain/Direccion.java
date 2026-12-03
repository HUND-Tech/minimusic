package com.ipn.mx.minimusic.persona.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Datos de ubicacion fisica asociados a una persona.
 */
@Entity
@Table(name = "direccion")
@Getter
@Setter
@NoArgsConstructor
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dir")
    private Integer idDir;

    @Column(name = "linea_direccion_1", nullable = false, length = 150)
    private String lineaDireccion1;

    @Column(name = "linea_direccion_2", length = 150)
    private String lineaDireccion2;

    @Column(name = "codigo_postal", nullable = false, length = 20)
    private String codigoPostal;

    @Column(name = "ciudad_localidad", nullable = false, length = 100)
    private String ciudadLocalidad;

    @Column(name = "codigo_pais_iso", nullable = false, length = 2, columnDefinition = "CHAR(2)")
    private String codigoPaisIso;

    @Column(name = "referencias")
    private String referencias;
}

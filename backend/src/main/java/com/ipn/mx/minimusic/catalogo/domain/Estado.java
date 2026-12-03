package com.ipn.mx.minimusic.catalogo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Catalogo de etapas del ciclo de vida de un demo (Pendiente, En revision, Aprobado, Rechazado).
 */
@Entity
@Table(name = "estado")
@Getter
@Setter
@NoArgsConstructor
public class Estado implements Catalogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estado")
    private Integer idEstado;

    @Column(name = "nombre_estado", nullable = false, unique = true, length = 60)
    private String nombreEstado;

    @Override
    public Integer getId() {
        return idEstado;
    }

    @Override
    public String getNombre() {
        return nombreEstado;
    }

    @Override
    public void setNombre(String nombre) {
        this.nombreEstado = nombre;
    }
}

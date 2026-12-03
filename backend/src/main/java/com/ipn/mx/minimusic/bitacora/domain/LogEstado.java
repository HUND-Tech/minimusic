package com.ipn.mx.minimusic.bitacora.domain;

import com.ipn.mx.minimusic.catalogo.domain.Estado;
import com.ipn.mx.minimusic.demo.domain.Demo;
import com.ipn.mx.minimusic.persona.domain.Persona;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Registro historico de un cambio de estado de un demo: quien lo hizo, cuando y por que.
 */
@Entity
@Table(name = "logs_estado")
@Getter
@Setter
@NoArgsConstructor
public class LogEstado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_log")
    private Integer idLog;

    @Column(name = "fecha_cambio", nullable = false)
    private LocalDateTime fechaCambio;

    @Column(length = 500)
    private String observaciones;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_demo", nullable = false)
    private Demo demo;

    /** Persona responsable del cambio. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_estado", nullable = false)
    private Estado estado;
}

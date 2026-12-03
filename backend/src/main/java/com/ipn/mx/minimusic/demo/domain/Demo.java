package com.ipn.mx.minimusic.demo.domain;

import com.ipn.mx.minimusic.catalogo.domain.Genero;
import com.ipn.mx.minimusic.persona.domain.Persona;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Pista musical enviada por un artista, con sus metadatos tecnicos y de autoria.
 * Su estado actual no se guarda aqui: es el del registro mas reciente en logs_estado.
 */
@Entity
@Table(name = "demo")
@Getter
@Setter
@NoArgsConstructor
public class Demo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_demo")
    private Integer idDemo;

    @Column(name = "nombre_demo", nullable = false, length = 150)
    private String nombreDemo;

    @Column(length = 150)
    private String album;

    @Column(name = "n_pista")
    private Short nPista;

    @Column(name = "n_disco")
    private Short nDisco;

    @Column(nullable = false)
    private Short anio;

    @Column(name = "fecha_subida", nullable = false)
    private LocalDate fechaSubida;

    private Short bpm;

    /** Ruta del audio; para pistas subidas al API es /api/archivos/{id}. */
    @Column(name = "dir_link", nullable = false)
    private String dirLink;

    /** Ruta de la imagen de portada (opcional). */
    @Column(name = "portada_link")
    private String portadaLink;

    @Column(name = "compartir_y_n", nullable = false)
    private Boolean compartir = Boolean.FALSE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_genero", nullable = false)
    private Genero genero;

    /** Artista que envia el demo. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona artista;
}

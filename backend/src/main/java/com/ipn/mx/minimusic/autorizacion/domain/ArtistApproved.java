package com.ipn.mx.minimusic.autorizacion.domain;

import com.ipn.mx.minimusic.demo.domain.Demo;
import com.ipn.mx.minimusic.persona.domain.Persona;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Consentimiento formal del artista sobre su demo (acepta o rechaza la propuesta del sello).
 */
@Entity
@Table(name = "artist_approved")
@Getter
@Setter
@NoArgsConstructor
public class ArtistApproved {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_artist_appr")
    private Integer idArtistAppr;

    @Column(name = "fecha_autoriz", nullable = false)
    private LocalDate fechaAutoriz;

    /** true si el artista autorizo, false si no. */
    @Column(name = "yes_no", nullable = false)
    private Boolean autorizado = Boolean.FALSE;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_demo", nullable = false, unique = true)
    private Demo demo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;
}

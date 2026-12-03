package com.ipn.mx.minimusic.contrato.domain;

import com.ipn.mx.minimusic.demo.domain.Demo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Contrato de un demo aprobado: el documento generado por el sello y, despues, el firmado por el artista.
 */
@Entity
@Table(name = "contrato")
@Getter
@Setter
@NoArgsConstructor
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_contrato")
    private Integer idContrato;

    /** Contrato generado por el sistema. */
    @Column(name = "url_contrato_g", nullable = false)
    private String urlContratoG;

    /** Contrato firmado que sube el artista (opcional). */
    @Column(name = "url_contrato_f")
    private String urlContratoF;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_demo", nullable = false, unique = true)
    private Demo demo;
}

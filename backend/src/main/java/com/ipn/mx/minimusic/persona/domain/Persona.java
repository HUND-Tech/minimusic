package com.ipn.mx.minimusic.persona.domain;

import com.ipn.mx.minimusic.catalogo.domain.Rol;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Registro central de usuarios: artistas que envian demos y personal del sello (evaluadores, administradores).
 */
@Entity
@Table(name = "persona")
@Getter
@Setter
@NoArgsConstructor
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_persona")
    private Integer idPersona;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(name = "apellido_p", nullable = false, length = 80)
    private String apellidoP;

    @Column(name = "apellido_m", length = 80)
    private String apellidoM;

    /** Nombre artistico; solo aplica a artistas. */
    @Column(name = "nombre_arts", length = 100)
    private String nombreArts;

    /** Destino de las notificaciones por correo. */
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(length = 20)
    private String telefono;

    @Column(name = "tel_code", length = 6)
    private String telCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_dir")
    private Direccion direccion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    /** Nombre para mostrar: el artistico si existe, si no el nombre completo. */
    public String getNombreVisible() {
        return nombreArts != null && !nombreArts.isBlank() ? nombreArts : getNombreCompleto();
    }

    public String getNombreCompleto() {
        return nombre + " " + apellidoP + (apellidoM != null && !apellidoM.isBlank() ? " " + apellidoM : "");
    }
}

package com.ipn.mx.minimusic.auth.domain;

import com.ipn.mx.minimusic.persona.domain.Persona;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Credenciales de acceso de una persona (relacion 1:1).
 */
@Entity
@Table(name = "login_sys")
@Getter
@Setter
@NoArgsConstructor
public class LoginSys {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_login")
    private Integer idLogin;

    @Column(nullable = false, unique = true, length = 60)
    private String usuario;

    /** Hash SHA-256 en hexadecimal; nunca se devuelve en las respuestas. */
    @Column(name = "password_h", nullable = false)
    private String passwordH;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_persona", nullable = false, unique = true)
    private Persona persona;
}

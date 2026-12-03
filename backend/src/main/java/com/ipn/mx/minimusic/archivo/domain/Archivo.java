package com.ipn.mx.minimusic.archivo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Archivo binario guardado en la base de datos (columna BYTEA): audios, portadas y contratos.
 * Guardarlo en la base de datos (y no en el disco del servidor) evita perderlo cuando la
 * plataforma de despliegue reinicia el contenedor, ya que su disco es efimero.
 */
@Entity
@Table(name = "archivo")
@Getter
@Setter
@NoArgsConstructor
public class Archivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_archivo")
    private Integer idArchivo;

    @Column(name = "nombre_original", nullable = false)
    private String nombreOriginal;

    /** Tipo MIME detectado a partir del contenido, no el que declara el cliente. */
    @Column(name = "tipo_mime", nullable = false, length = 100)
    private String tipoMime;

    @Column(name = "tamanio_bytes", nullable = false)
    private Long tamanioBytes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategoriaArchivo categoria;

    @Column(nullable = false)
    private byte[] datos;

    @Column(name = "fecha_subida", nullable = false)
    private LocalDateTime fechaSubida;
}

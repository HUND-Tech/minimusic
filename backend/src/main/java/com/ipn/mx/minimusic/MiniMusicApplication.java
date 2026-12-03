package com.ipn.mx.minimusic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * MiniMusic RCRDS: API REST para la recepcion, evaluacion y seguimiento de demos musicales
 * del departamento de Artistas y Repertorio (A&amp;R) de un sello discografico.
 * <p>
 * {@link EnableAsync} permite enviar las notificaciones por correo en segundo plano,
 * sin hacer esperar al cliente que sube un demo o cambia su estado.
 */
@EnableAsync
@SpringBootApplication
public class MiniMusicApplication {

    public static void main(String[] args) {
        SpringApplication.run(MiniMusicApplication.class, args);
    }
}

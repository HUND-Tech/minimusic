package com.ipn.mx.minimusic.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Datos generales que muestra Swagger UI (springdoc-openapi).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI miniMusicOpenApi(@Value("${app.public-url}") String urlPublica) {
        return new OpenAPI()
                .info(new Info()
                        .title("MiniMusic RCRDS API")
                        .version("1.0.0")
                        .description("""
                                API REST para la gestion de demos musicales del departamento de A&R:
                                registro de artistas, subida de pistas (.mp3) y portadas, evaluacion con \
                                bitacora de estados, contratos en PDF, reportes y notificaciones por correo \
                                (SMTP de Gmail). Base de datos PostgreSQL en la nube (YugabyteDB).""")
                        .contact(new Contact().name("Perez Rodriguez Alexis Gael / Rodriguez Cuautle Irving Axel - ESCOM IPN 7CM2")))
                .servers(List.of(new Server().url(urlPublica).description("Servidor del API")));
    }
}

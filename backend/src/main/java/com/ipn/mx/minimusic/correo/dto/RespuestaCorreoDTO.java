package com.ipn.mx.minimusic.correo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Confirmacion de un correo enviado.
 */
@Schema(description = "Resultado del envio de un correo")
public record RespuestaCorreoDTO(
        @Schema(example = "Correo enviado correctamente") String mensaje,
        @Schema(example = "nova.ray@example.com") String destinatario,
        @Schema(example = "Tu demo cambio de estado") String asunto,
        @Schema(example = "contrato_demo_1.pdf") String adjunto,
        LocalDateTime fechaEnvio) {
}

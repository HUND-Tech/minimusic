package com.ipn.mx.minimusic.correo.service;

import com.ipn.mx.minimusic.correo.dto.Adjunto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Notificaciones automaticas al artista. Se ejecutan en segundo plano (@Async): si Gmail tarda o
 * falla, la operacion principal (subir el demo, cambiar su estado) no se ve afectada; el error
 * queda registrado en el log.
 * <p>
 * Recibe solo datos simples (no entidades JPA) porque corre fuera de la transaccion.
 */
@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    private final CorreoService correo;

    public NotificacionService(CorreoService correo) {
        this.correo = correo;
    }

    /** Aviso al artista de que su demo se recibio y quedo pendiente de evaluacion. */
    @Async
    public void demoRecibido(String email, String artista, int idDemo, String nombreDemo) {
        String asunto = "Recibimos tu demo: " + nombreDemo;
        String html = "<p>Hola <b>" + CorreoService.html(artista) + "</b>,</p>"
                + "<p>Tu demo <b>" + CorreoService.html(nombreDemo) + "</b> (folio #" + idDemo + ") se registro "
                + "correctamente y quedo en estado <b>Pendiente</b>.</p>"
                + "<p>Nuestro equipo de A&amp;R lo evaluara y te avisaremos por este medio cada vez que cambie su estado.</p>";
        String texto = "Hola " + artista + ", tu demo " + nombreDemo + " (folio #" + idDemo
                + ") se registro y quedo en estado Pendiente.";
        enviarSinFallar(email, asunto, html, texto, null);
    }

    /**
     * Aviso de cambio de estado. Si el demo se aprobo, se adjunta el contrato generado.
     */
    @Async
    public void cambioDeEstado(String email, String artista, int idDemo, String nombreDemo, String estado,
                               String observaciones, String evaluador, Adjunto contrato) {
        enviarSinFallar(email, asuntoCambio(nombreDemo, estado),
                htmlCambio(artista, idDemo, nombreDemo, estado, observaciones, evaluador, contrato != null),
                textoCambio(artista, nombreDemo, estado, observaciones), contrato);
    }

    /** Version sincrona del aviso de cambio de estado, para el endpoint que reenvia la notificacion. */
    public void cambioDeEstadoAhora(String email, String artista, int idDemo, String nombreDemo, String estado,
                                    String observaciones, String evaluador, Adjunto contrato) {
        correo.enviar(email, asuntoCambio(nombreDemo, estado),
                htmlCambio(artista, idDemo, nombreDemo, estado, observaciones, evaluador, contrato != null),
                textoCambio(artista, nombreDemo, estado, observaciones), contrato);
    }

    private static String asuntoCambio(String nombreDemo, String estado) {
        return "Tu demo \"" + nombreDemo + "\" ahora esta: " + estado;
    }

    private static String htmlCambio(String artista, int idDemo, String nombreDemo, String estado,
                                     String observaciones, String evaluador, boolean conContrato) {
        String color = switch (estado) {
            case "Aprobado" -> "#059669";
            case "Rechazado" -> "#dc2626";
            case "En revision" -> "#2563eb";
            default -> "#d97706";
        };
        StringBuilder html = new StringBuilder()
                .append("<p>Hola <b>").append(CorreoService.html(artista)).append("</b>,</p>")
                .append("<p>El estado de tu demo <b>").append(CorreoService.html(nombreDemo))
                .append("</b> (folio #").append(idDemo).append(") cambio a:</p>")
                .append("<p style=\"font-size:20px;font-weight:bold;color:").append(color).append("\">")
                .append(CorreoService.html(estado)).append("</p>");
        if (observaciones != null && !observaciones.isBlank()) {
            html.append("<p><b>Observaciones de ").append(CorreoService.html(evaluador)).append(":</b><br>")
                    .append(CorreoService.html(observaciones)).append("</p>");
        }
        if (conContrato) {
            html.append("<p>Felicidades. Adjuntamos tu contrato; revisalo, firmalo y subelo de nuevo a la plataforma.</p>");
        }
        return html.toString();
    }

    private static String textoCambio(String artista, String nombreDemo, String estado, String observaciones) {
        return "Hola " + artista + ", tu demo " + nombreDemo + " cambio al estado " + estado + "."
                + (observaciones == null ? "" : " Observaciones: " + observaciones);
    }

    private void enviarSinFallar(String email, String asunto, String html, String texto, Adjunto adjunto) {
        if (!correo.configurado()) {
            log.warn("Correo no configurado (MAIL_USER vacio); no se envio '{}' a {}", asunto, email);
            return;
        }
        try {
            correo.enviar(email, asunto, html, texto, adjunto);
        } catch (RuntimeException e) {
            log.error("No se pudo enviar la notificacion '{}' a {}: {}", asunto, email, e.getMessage());
        }
    }
}

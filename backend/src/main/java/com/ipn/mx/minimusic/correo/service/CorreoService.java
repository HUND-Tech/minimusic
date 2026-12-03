package com.ipn.mx.minimusic.correo.service;

import com.ipn.mx.minimusic.correo.dto.Adjunto;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.util.HtmlUtils;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Envia correos HTML (con adjunto opcional) por SMTP de Gmail usando JavaMailSender y MimeMessageHelper.
 */
@Service
public class CorreoService {

    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final JavaMailSender mailSender;
    private final String remitente;

    public CorreoService(JavaMailSender mailSender, @Value("${spring.mail.username}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    /** true si hay una cuenta SMTP configurada (variable MAIL_USER). */
    public boolean configurado() {
        return StringUtils.hasText(remitente);
    }

    /**
     * Envia el correo y espera la respuesta del servidor SMTP.
     *
     * @param contenidoHtml cuerpo ya escapado (fragmento HTML) que se inserta en la plantilla
     * @param adjunto       archivo adjunto o null
     */
    public void enviar(String destinatario, String asunto, String contenidoHtml, String textoPlano, Adjunto adjunto) {
        validarDestinatario(destinatario);
        if (!configurado()) {
            throw new com.ipn.mx.minimusic.comun.ServicioNoDisponibleException("El correo no esta configurado: define MAIL_USER y MAIL_PASSWORD");
        }
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            // multipart = true: permite combinar texto plano, HTML y archivos adjuntos
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, StandardCharsets.UTF_8.name());
            helper.setFrom(remitente, "MiniMusic RCRDS");
            helper.setTo(destinatario.trim());
            helper.setSubject(asunto);
            helper.setText(textoPlano, plantilla(asunto, contenidoHtml));
            if (adjunto != null) {
                helper.addAttachment(adjunto.nombre(), new ByteArrayResource(adjunto.datos()), adjunto.tipoMime());
            }
            mailSender.send(mensaje);
            log.info("Correo '{}' enviado a {}", asunto, destinatario);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            throw new MailPreparationException("No se pudo preparar el correo: " + e.getMessage(), e);
        }
    }

    public static void validarDestinatario(String destinatario) {
        if (!StringUtils.hasText(destinatario) || !EMAIL.matcher(destinatario.trim()).matches()) {
            throw new IllegalArgumentException("El destinatario no es un correo electronico valido");
        }
    }

    /** Escapa texto del usuario para insertarlo en el HTML y conserva los saltos de linea. */
    public static String html(String texto) {
        return texto == null ? "" : HtmlUtils.htmlEscape(texto).replace("\n", "<br>");
    }

    private static String plantilla(String titulo, String contenido) {
        return """
                <div style="font-family:Arial,Helvetica,sans-serif;max-width:600px;margin:auto;border:1px solid #e5e5e5;border-radius:8px;overflow:hidden">
                  <div style="background:#111827;color:#fff;padding:18px 22px">
                    <div style="font-size:12px;letter-spacing:3px;color:#f59e0b">MINIMUSIC RCRDS</div>
                    <h2 style="margin:6px 0 0">%s</h2>
                  </div>
                  <div style="padding:20px 22px;color:#1f2937;line-height:1.5">%s</div>
                  <div style="background:#f3f4f6;padding:10px 22px;font-size:12px;color:#6b7280">
                    Mensaje automatico del sistema de gestion de demos A&amp;R. No respondas a este correo.
                  </div>
                </div>
                """.formatted(HtmlUtils.htmlEscape(titulo), contenido);
    }
}

package com.ipn.mx.minimusic.correo.controller;

import com.ipn.mx.minimusic.bitacora.service.BitacoraService;
import com.ipn.mx.minimusic.comun.ErrorDTO;
import com.ipn.mx.minimusic.correo.dto.Adjunto;
import com.ipn.mx.minimusic.correo.dto.RespuestaCorreoDTO;
import com.ipn.mx.minimusic.correo.service.CorreoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/correos")
@Tag(name = "Correos", description = "Envio de correos por SMTP de Gmail (con archivo adjunto opcional)")
public class CorreoController {

    private static final long MAX_ADJUNTO = 20L * 1024 * 1024;

    private final CorreoService correo;
    private final BitacoraService bitacora;

    public CorreoController(CorreoService correo, BitacoraService bitacora) {
        this.correo = correo;
        this.bitacora = bitacora;
    }

    @PostMapping(value = "/enviar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Envia un correo con adjunto opcional",
            description = "Por ejemplo, para mandar a un artista una pista o un documento.")
    @ApiResponse(responseCode = "200", description = "Correo enviado")
    @ApiResponse(responseCode = "400", description = "Destinatario, asunto o mensaje invalidos",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    @ApiResponse(responseCode = "502", description = "Gmail rechazo el envio",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    @ApiResponse(responseCode = "503", description = "El correo no esta configurado en el servidor",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public RespuestaCorreoDTO enviar(
            @Parameter(description = "Correo del destinatario") @RequestParam String destinatario,
            @RequestParam String asunto,
            @Parameter(description = "Texto del mensaje") @RequestParam String mensaje,
            @Parameter(description = "Archivo adjunto (opcional, max. 20 MB)")
            @RequestParam(value = "archivo", required = false) MultipartFile archivo) {
        if (!StringUtils.hasText(asunto) || asunto.length() > 200) {
            throw new IllegalArgumentException("El asunto es obligatorio (maximo 200 caracteres)");
        }
        if (!StringUtils.hasText(mensaje)) {
            throw new IllegalArgumentException("El mensaje es obligatorio");
        }
        Adjunto adjunto = null;
        if (archivo != null && !archivo.isEmpty()) {
            if (archivo.getSize() > MAX_ADJUNTO) {
                throw new IllegalArgumentException("El adjunto no puede superar 20 MB");
            }
            try {
                String nombre = StringUtils.getFilename(archivo.getOriginalFilename());
                adjunto = new Adjunto(StringUtils.hasText(nombre) ? nombre : "adjunto",
                        StringUtils.hasText(archivo.getContentType()) ? archivo.getContentType() : "application/octet-stream",
                        archivo.getBytes());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        correo.enviar(destinatario, asunto, "<p>" + CorreoService.html(mensaje) + "</p>", mensaje, adjunto);
        return new RespuestaCorreoDTO("Correo enviado correctamente", destinatario.trim(), asunto,
                adjunto == null ? null : adjunto.nombre(), LocalDateTime.now());
    }

    @PostMapping("/demos/{idDemo}/notificar")
    @Operation(summary = "Reenvia al artista el aviso del estado actual de su demo",
            description = "Si el demo esta aprobado se adjunta su contrato PDF.")
    @ApiResponse(responseCode = "200", description = "Correo enviado")
    @ApiResponse(responseCode = "404", description = "El demo no existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    @ApiResponse(responseCode = "502", description = "Gmail rechazo el envio",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public RespuestaCorreoDTO notificarDemo(@PathVariable Integer idDemo) {
        return bitacora.reenviarNotificacion(idDemo);
    }
}

package com.ipn.mx.minimusic.comun;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.List;

/**
 * Traduce las excepciones de todos los controladores a respuestas HTTP con un {@link ErrorDTO}.
 */
@RestControllerAdvice
public class ManejadorGlobalErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalErrores.class);

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorDTO> noEncontrado(RecursoNoEncontradoException e) {
        return respuesta(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorDTO> reglaNegocio(ReglaNegocioException e) {
        return respuesta(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorDTO> credenciales(CredencialesInvalidasException e) {
        return respuesta(HttpStatus.UNAUTHORIZED, e.getMessage(), null);
    }

    /** Errores de Bean Validation en un @RequestBody o @ModelAttribute. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> validacion(MethodArgumentNotValidException e) {
        List<String> detalles = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();
        return respuesta(HttpStatus.BAD_REQUEST, "Los datos enviados no son validos", detalles);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorDTO> validacionParametros(HandlerMethodValidationException e) {
        List<String> detalles = e.getAllErrors().stream()
                .map(err -> err.getDefaultMessage())
                .toList();
        return respuesta(HttpStatus.BAD_REQUEST, "Los parametros enviados no son validos", detalles);
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorDTO> peticionInvalida(Exception e) {
        String mensaje = e instanceof HttpMessageNotReadableException
                ? "El cuerpo de la peticion no es un JSON valido" : e.getMessage();
        return respuesta(HttpStatus.BAD_REQUEST, mensaje, null);
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MissingServletRequestPartException.class})
    public ResponseEntity<ErrorDTO> faltaParametro(Exception e) {
        String campo = e instanceof MissingServletRequestPartException p ? p.getRequestPartName()
                : ((MissingServletRequestParameterException) e).getParameterName();
        return respuesta(HttpStatus.BAD_REQUEST, "Falta el parametro obligatorio '" + campo + "'", null);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorDTO> archivoGrande(MaxUploadSizeExceededException e) {
        return respuesta(HttpStatus.CONTENT_TOO_LARGE,
                "El archivo supera el tamano maximo permitido (audio 20 MB, imagen 5 MB)", null);
    }

    /** Llaves duplicadas (UNIQUE) o registros que otros todavia referencian (FK). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDTO> integridad(DataIntegrityViolationException e) {
        String causa = e.getMostSpecificCause().getMessage();
        log.warn("Violacion de integridad: {}", causa);
        String mensaje = causa != null && causa.toLowerCase().contains("foreign key")
                ? "El registro esta relacionado con otros datos y no se puede modificar o eliminar"
                : "El registro viola una restriccion de la base de datos (valor duplicado o invalido)";
        return respuesta(HttpStatus.CONFLICT, mensaje, causa == null ? null : List.of(causa));
    }

    @ExceptionHandler(MailAuthenticationException.class)
    public ResponseEntity<ErrorDTO> autenticacionCorreo(MailAuthenticationException e) {
        log.error("Gmail rechazo la autenticacion SMTP", e);
        return respuesta(HttpStatus.BAD_GATEWAY,
                "Gmail rechazo las credenciales SMTP. Revisa MAIL_USER y la contrasena de aplicacion", null);
    }

    @ExceptionHandler(MailException.class)
    public ResponseEntity<ErrorDTO> errorCorreo(MailException e) {
        log.error("Error al enviar el correo", e);
        return respuesta(HttpStatus.BAD_GATEWAY, "No se pudo enviar el correo: " + e.getMessage(), null);
    }

    /** Servicio no disponible por configuracion (por ejemplo, correo sin credenciales). */
    @ExceptionHandler(ServicioNoDisponibleException.class)
    public ResponseEntity<ErrorDTO> noDisponible(ServicioNoDisponibleException e) {
        return respuesta(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage(), null);
    }

    /** Cualquier otro error: se registra completo en el log y al cliente solo se le da un mensaje generico. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> inesperado(Exception e) throws Exception {
        if (e instanceof org.springframework.web.ErrorResponse) {
            throw e; // 404 de ruta, 405 de metodo, etc.: los resuelve Spring con su codigo correcto
        }
        log.error("Error no controlado", e);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrio un error interno en el servidor", null);
    }

    private static ResponseEntity<ErrorDTO> respuesta(HttpStatus estado, String mensaje, List<String> detalles) {
        return ResponseEntity.status(estado)
                .body(ErrorDTO.of(estado.value(), estado.getReasonPhrase(), mensaje, detalles));
    }
}

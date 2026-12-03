package com.ipn.mx.minimusic.demo.controller;

import com.ipn.mx.minimusic.comun.ErrorDTO;
import com.ipn.mx.minimusic.demo.dto.DemoDTO;
import com.ipn.mx.minimusic.demo.dto.DemoFormulario;
import com.ipn.mx.minimusic.demo.dto.DemoRequest;
import com.ipn.mx.minimusic.demo.service.DemoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/demos")
@Tag(name = "Demos", description = "Pistas enviadas por los artistas: alta con audio .mp3 y portada, consulta y filtros")
public class DemoController {

    private final DemoService service;

    public DemoController(DemoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista los demos con su estado actual",
            description = "Todos los filtros son opcionales y se pueden combinar.")
    public List<DemoDTO> listar(
            @Parameter(description = "Estado actual: Pendiente, En revision, Aprobado o Rechazado")
            @RequestParam(required = false) String estado,
            @Parameter(description = "Id del genero") @RequestParam(required = false) Integer idGenero,
            @Parameter(description = "Id del artista") @RequestParam(required = false) Integer idPersona) {
        return service.listar(estado, idGenero, idPersona);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un demo por id")
    @ApiResponse(responseCode = "200", description = "Demo encontrado")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public DemoDTO obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @PostMapping(value = "/subir", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Sube un demo completo: datos, pista .mp3 y portada",
            description = "Guarda el audio y la portada, registra el demo en estado Pendiente y envia un "
                    + "correo de confirmacion al artista.")
    @ApiResponse(responseCode = "201", description = "Demo registrado")
    @ApiResponse(responseCode = "400", description = "Datos o archivos invalidos",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    @ApiResponse(responseCode = "409", description = "La persona no es artista",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    @ApiResponse(responseCode = "413", description = "Archivo demasiado grande",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public DemoDTO subir(@Valid @ModelAttribute DemoFormulario datos,
                         @Parameter(description = "Pista de audio .mp3 (max. 20 MB)")
                         @RequestParam("audio") MultipartFile audio,
                         @Parameter(description = "Portada JPG, PNG o WEBP (max. 5 MB, opcional)")
                         @RequestParam(value = "portada", required = false) MultipartFile portada) {
        return service.subir(datos, audio, portada);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un demo con JSON",
            description = "dirLink debe apuntar a un audio ya subido (POST /api/archivos con categoria AUDIO).")
    @ApiResponse(responseCode = "201", description = "Demo registrado")
    @ApiResponse(responseCode = "400", description = "Datos invalidos",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public DemoDTO crear(@Valid @RequestBody DemoRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza los datos de un demo")
    @ApiResponse(responseCode = "200", description = "Actualizado")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public DemoDTO actualizar(@PathVariable Integer id, @Valid @RequestBody DemoRequest request) {
        return service.actualizar(id, request);
    }

    @PostMapping(value = "/{id}/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Reemplaza la pista .mp3 del demo")
    @ApiResponse(responseCode = "200", description = "Audio reemplazado")
    @ApiResponse(responseCode = "400", description = "No es un .mp3 valido",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public DemoDTO cambiarAudio(@PathVariable Integer id, @RequestParam("audio") MultipartFile audio) {
        return service.cambiarAudio(id, audio);
    }

    @PostMapping(value = "/{id}/portada", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Pone o reemplaza la portada del demo")
    @ApiResponse(responseCode = "200", description = "Portada actualizada")
    @ApiResponse(responseCode = "400", description = "No es una imagen JPG, PNG o WEBP",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public DemoDTO cambiarPortada(@PathVariable Integer id, @RequestParam("portada") MultipartFile portada) {
        return service.cambiarPortada(id, portada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un demo con su bitacora, contrato, autorizacion y archivos")
    @ApiResponse(responseCode = "204", description = "Eliminado")
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}

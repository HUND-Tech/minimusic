package com.ipn.mx.minimusic.archivo.controller;

import com.ipn.mx.minimusic.archivo.domain.Archivo;
import com.ipn.mx.minimusic.archivo.domain.CategoriaArchivo;
import com.ipn.mx.minimusic.archivo.dto.ArchivoDTO;
import com.ipn.mx.minimusic.archivo.service.ArchivoService;
import com.ipn.mx.minimusic.comun.ErrorDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/archivos")
@Tag(name = "Archivos", description = "Subida, almacenamiento y recuperacion de pistas .mp3, portadas y contratos PDF")
public class ArchivoController {

    private final ArchivoService service;

    public ArchivoController(ArchivoService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Sube un archivo",
            description = "AUDIO: .mp3 hasta 20 MB. PORTADA: JPG/PNG/WEBP hasta 5 MB. "
                    + "CONTRATO: PDF hasta 10 MB. El formato se valida con el contenido del archivo.")
    @ApiResponse(responseCode = "201", description = "Archivo guardado")
    @ApiResponse(responseCode = "400", description = "Formato no permitido o archivo vacio",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    @ApiResponse(responseCode = "413", description = "Supera el tamano maximo",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public ArchivoDTO subir(@RequestParam("archivo") MultipartFile archivo,
                            @RequestParam(defaultValue = "OTRO") CategoriaArchivo categoria) {
        return service.guardar(archivo, categoria);
    }

    @GetMapping
    @Operation(summary = "Lista los archivos guardados (sin su contenido)")
    public List<ArchivoDTO> listar(@RequestParam(required = false) CategoriaArchivo categoria) {
        return service.listar(categoria);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Devuelve el contenido del archivo para reproducirlo o mostrarlo en el navegador",
            description = "Admite peticiones Range, para que el reproductor de audio pueda adelantar la pista.")
    @ApiResponse(responseCode = "200", description = "Contenido del archivo")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public ResponseEntity<Resource> ver(@PathVariable Integer id) {
        return contenido(service.obtener(id), false);
    }

    @GetMapping("/{id}/descargar")
    @Operation(summary = "Descarga el archivo con su nombre original")
    @ApiResponse(responseCode = "200", description = "Contenido del archivo")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public ResponseEntity<Resource> descargar(@Parameter(description = "Id del archivo") @PathVariable Integer id) {
        return contenido(service.obtener(id), true);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un archivo")
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }

    /**
     * Devolver un Resource permite que Spring atienda por si solo las peticiones Range (206).
     */
    private static ResponseEntity<Resource> contenido(Archivo a, boolean adjunto) {
        ContentDisposition disposicion = (adjunto ? ContentDisposition.attachment() : ContentDisposition.inline())
                .filename(a.getNombreOriginal(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(a.getTipoMime()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicion.toString())
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                .body(new ByteArrayResource(a.getDatos()));
    }
}

package com.ipn.mx.minimusic.contrato.controller;

import com.ipn.mx.minimusic.comun.ErrorDTO;
import com.ipn.mx.minimusic.contrato.dto.ContratoDTO;
import com.ipn.mx.minimusic.contrato.dto.ContratoRequest;
import com.ipn.mx.minimusic.contrato.service.ContratoService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/contratos")
@Tag(name = "Contratos", description = "Contratos PDF de los demos aprobados")
public class ContratoController {

    private final ContratoService service;

    public ContratoController(ContratoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista los contratos")
    public List<ContratoDTO> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un contrato por id")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public ContratoDTO obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @GetMapping("/demo/{idDemo}")
    @Operation(summary = "Obtiene el contrato de un demo")
    @ApiResponse(responseCode = "404", description = "El demo no tiene contrato",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public ContratoDTO obtenerPorDemo(@PathVariable Integer idDemo) {
        return service.obtenerPorDemo(idDemo);
    }

    @PostMapping("/generar/{idDemo}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Genera el contrato PDF de un demo aprobado",
            description = "Normalmente no hace falta: el contrato se genera solo cuando el demo pasa a Aprobado.")
    @ApiResponse(responseCode = "201", description = "Contrato generado")
    @ApiResponse(responseCode = "409", description = "El demo no esta aprobado o ya tiene contrato",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public ContratoDTO generar(@PathVariable Integer idDemo) {
        return service.generarYDevolver(idDemo);
    }

    @PostMapping(value = "/{id}/firmado", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Sube el contrato firmado por el artista (PDF)")
    @ApiResponse(responseCode = "200", description = "Contrato firmado guardado")
    @ApiResponse(responseCode = "400", description = "No es un PDF",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public ContratoDTO subirFirmado(@PathVariable Integer id, @RequestParam("archivo") MultipartFile archivo) {
        return service.subirFirmado(id, archivo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un contrato manualmente")
    @ApiResponse(responseCode = "409", description = "El demo ya tiene contrato",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public ContratoDTO crear(@Valid @RequestBody ContratoRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza las rutas de un contrato")
    public ContratoDTO actualizar(@PathVariable Integer id, @Valid @RequestBody ContratoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un contrato y sus PDFs")
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}

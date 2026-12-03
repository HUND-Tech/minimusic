package com.ipn.mx.minimusic.autorizacion.controller;

import com.ipn.mx.minimusic.autorizacion.dto.AutorizacionDTO;
import com.ipn.mx.minimusic.autorizacion.dto.AutorizacionRequest;
import com.ipn.mx.minimusic.autorizacion.service.AutorizacionService;
import com.ipn.mx.minimusic.comun.ErrorDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/autorizaciones")
@Tag(name = "Autorizaciones del artista", description = "Consentimiento del artista sobre su demo (artist_approved)")
public class AutorizacionController {

    private final AutorizacionService service;

    public AutorizacionController(AutorizacionService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista las autorizaciones")
    public List<AutorizacionDTO> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una autorizacion por id")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public AutorizacionDTO obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @GetMapping("/demo/{idDemo}")
    @Operation(summary = "Obtiene la autorizacion de un demo")
    @ApiResponse(responseCode = "404", description = "El demo no tiene autorizacion",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public AutorizacionDTO obtenerPorDemo(@PathVariable Integer idDemo) {
        return service.obtenerPorDemo(idDemo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra la autorizacion del artista")
    @ApiResponse(responseCode = "201", description = "Registrada")
    @ApiResponse(responseCode = "409", description = "No es el artista del demo o el demo ya tiene autorizacion",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public AutorizacionDTO crear(@Valid @RequestBody AutorizacionRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cambia la respuesta del artista")
    public AutorizacionDTO actualizar(@PathVariable Integer id, @Valid @RequestBody AutorizacionRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina una autorizacion")
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}

package com.ipn.mx.minimusic.persona.controller;

import com.ipn.mx.minimusic.comun.ErrorDTO;
import com.ipn.mx.minimusic.persona.dto.DireccionDTO;
import com.ipn.mx.minimusic.persona.service.DireccionService;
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
@RequestMapping("/api/direcciones")
@Tag(name = "Direcciones", description = "CRUD de direcciones de las personas")
public class DireccionController {

    private final DireccionService service;

    public DireccionController(DireccionService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista todas las direcciones")
    public List<DireccionDTO> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una direccion por id")
    @ApiResponse(responseCode = "200", description = "Direccion encontrada")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public DireccionDTO obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra una direccion")
    @ApiResponse(responseCode = "201", description = "Creada")
    @ApiResponse(responseCode = "400", description = "Datos invalidos",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public DireccionDTO crear(@Valid @RequestBody DireccionDTO dto) {
        return service.crear(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza una direccion")
    @ApiResponse(responseCode = "200", description = "Actualizada")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public DireccionDTO actualizar(@PathVariable Integer id, @Valid @RequestBody DireccionDTO dto) {
        return service.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina una direccion (las personas que la usaban quedan sin direccion)")
    @ApiResponse(responseCode = "204", description = "Eliminada")
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}

package com.ipn.mx.minimusic.catalogo.controller;

import com.ipn.mx.minimusic.catalogo.dto.CatalogoDTO;
import com.ipn.mx.minimusic.catalogo.dto.CatalogoRequest;
import com.ipn.mx.minimusic.catalogo.service.EstadoService;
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
@RequestMapping("/api/estados")
@Tag(name = "Catalogo: Estados de un demo", description = "CRUD del catalogo estado")
public class EstadoController {

    private final EstadoService service;

    public EstadoController(EstadoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista todos los registros del catalogo estado")
    public List<CatalogoDTO> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un registro del catalogo estado por id")
    @ApiResponse(responseCode = "200", description = "Registro encontrado")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public CatalogoDTO obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un registro en el catalogo estado")
    @ApiResponse(responseCode = "201", description = "Creado")
    @ApiResponse(responseCode = "400", description = "Nombre vacio o demasiado largo",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    @ApiResponse(responseCode = "409", description = "El nombre ya existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public CatalogoDTO crear(@Valid @RequestBody CatalogoRequest request) {
        return service.crear(request.nombre());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Renombra un registro del catalogo estado")
    @ApiResponse(responseCode = "200", description = "Actualizado")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public CatalogoDTO actualizar(@PathVariable Integer id, @Valid @RequestBody CatalogoRequest request) {
        return service.actualizar(id, request.nombre());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un registro del catalogo estado")
    @ApiResponse(responseCode = "204", description = "Eliminado")
    @ApiResponse(responseCode = "409", description = "Esta en uso por otros registros",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}

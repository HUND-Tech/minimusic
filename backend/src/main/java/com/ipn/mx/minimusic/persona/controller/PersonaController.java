package com.ipn.mx.minimusic.persona.controller;

import com.ipn.mx.minimusic.comun.ErrorDTO;
import com.ipn.mx.minimusic.persona.dto.PersonaDTO;
import com.ipn.mx.minimusic.persona.dto.PersonaRequest;
import com.ipn.mx.minimusic.persona.service.PersonaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personas")
@Tag(name = "Personas", description = "Artistas y personal del sello (evaluadores A&R, administradores)")
public class PersonaController {

    private final PersonaService service;

    public PersonaController(PersonaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista personas, opcionalmente filtradas por rol")
    public List<PersonaDTO> listar(
            @Parameter(description = "Id del rol (1 Artista, 2 Evaluador A&R, 3 Administrador)")
            @RequestParam(required = false) Integer idRol) {
        return service.listar(idRol);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una persona por id")
    @ApiResponse(responseCode = "200", description = "Persona encontrada")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public PersonaDTO obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra una persona (con direccion opcional)")
    @ApiResponse(responseCode = "201", description = "Creada")
    @ApiResponse(responseCode = "400", description = "Datos invalidos",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    @ApiResponse(responseCode = "409", description = "El correo ya esta registrado",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public PersonaDTO crear(@Valid @RequestBody PersonaRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza los datos de una persona")
    @ApiResponse(responseCode = "200", description = "Actualizada")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public PersonaDTO actualizar(@PathVariable Integer id, @Valid @RequestBody PersonaRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina una persona (y su cuenta de acceso)")
    @ApiResponse(responseCode = "204", description = "Eliminada")
    @ApiResponse(responseCode = "409", description = "Tiene demos o registros en la bitacora",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}

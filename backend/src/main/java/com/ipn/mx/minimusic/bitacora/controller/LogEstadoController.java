package com.ipn.mx.minimusic.bitacora.controller;

import com.ipn.mx.minimusic.bitacora.dto.LogEstadoDTO;
import com.ipn.mx.minimusic.bitacora.dto.LogEstadoRequest;
import com.ipn.mx.minimusic.bitacora.service.BitacoraService;
import com.ipn.mx.minimusic.comun.ErrorDTO;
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
@RequestMapping("/api/logs-estado")
@Tag(name = "Bitacora de estados", description = "Evaluacion de demos: cada cambio de estado queda registrado")
public class LogEstadoController {

    private final BitacoraService service;

    public LogEstadoController(BitacoraService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Historial de cambios de estado (de todos los demos o de uno)")
    public List<LogEstadoDTO> listar(
            @Parameter(description = "Id del demo (opcional)") @RequestParam(required = false) Integer idDemo) {
        return service.listar(idDemo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un registro de la bitacora")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public LogEstadoDTO obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cambia el estado de un demo",
            description = "Notifica al artista por correo. Si el nuevo estado es Aprobado se genera el contrato "
                    + "PDF y se envia adjunto.")
    @ApiResponse(responseCode = "201", description = "Estado cambiado")
    @ApiResponse(responseCode = "409", description = "Lo intenta un artista o el demo ya esta en ese estado",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public LogEstadoDTO registrar(@Valid @RequestBody LogEstadoRequest request) {
        return service.registrar(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Corrige un registro de la bitacora (sin notificar)")
    public LogEstadoDTO actualizar(@PathVariable Integer id, @Valid @RequestBody LogEstadoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un registro de la bitacora")
    @ApiResponse(responseCode = "409", description = "Es el unico registro del demo",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}

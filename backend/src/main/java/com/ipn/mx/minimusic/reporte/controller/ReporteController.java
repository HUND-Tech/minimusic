package com.ipn.mx.minimusic.reporte.controller;

import com.ipn.mx.minimusic.demo.dto.DemoDTO;
import com.ipn.mx.minimusic.demo.service.DemoService;
import com.ipn.mx.minimusic.reporte.dto.ReporteGlobalDTO;
import com.ipn.mx.minimusic.reporte.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes", description = "Estado global de los demos y filtros por estado (JSON y PDF)")
public class ReporteController {

    private final ReporteService service;
    private final DemoService demoService;

    public ReporteController(ReporteService service, DemoService demoService) {
        this.service = service;
        this.demoService = demoService;
    }

    @GetMapping("/global")
    @Operation(summary = "Conteo y porcentaje de demos por estado actual")
    public ReporteGlobalDTO global() {
        return service.global();
    }

    @GetMapping("/demos")
    @Operation(summary = "Demos filtrados por su estado actual")
    public List<DemoDTO> demos(
            @Parameter(description = "Pendiente, En revision, Aprobado o Rechazado; vacio = todos")
            @RequestParam(required = false) String estado) {
        return demoService.listar(estado, null, null);
    }

    @GetMapping(value = "/demos/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "Reporte PDF del estado global, opcionalmente filtrado por estado")
    @ApiResponse(responseCode = "200", description = "Documento PDF",
            content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE))
    public ResponseEntity<byte[]> pdf(@RequestParam(required = false) String estado) {
        String nombre = "reporte_demos" + (estado == null || estado.isBlank() ? "" : "_" + estado.replace(' ', '_'))
                + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(nombre).build().toString())
                .body(service.pdf(estado));
    }
}

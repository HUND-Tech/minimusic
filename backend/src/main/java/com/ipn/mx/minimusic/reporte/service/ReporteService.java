package com.ipn.mx.minimusic.reporte.service;

import com.ipn.mx.minimusic.catalogo.dto.CatalogoDTO;
import com.ipn.mx.minimusic.catalogo.service.EstadoService;
import com.ipn.mx.minimusic.demo.dto.DemoDTO;
import com.ipn.mx.minimusic.demo.service.DemoService;
import com.ipn.mx.minimusic.reporte.dto.ReporteGlobalDTO;
import com.ipn.mx.minimusic.reporte.dto.ResumenEstadoDTO;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Reportes del requerimiento "estado global de todos los demos y filtros por estado".
 */
@Service
public class ReporteService {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Color OSCURO = new Color(17, 24, 39);
    private static final Color ACENTO = new Color(245, 158, 11);

    private final DemoService demoService;
    private final EstadoService estadoService;

    public ReporteService(DemoService demoService, EstadoService estadoService) {
        this.demoService = demoService;
        this.estadoService = estadoService;
    }

    /** Conteo por estado; incluye en 0 los estados del catalogo que no tienen demos. */
    @Transactional(readOnly = true)
    public ReporteGlobalDTO global() {
        java.util.List<DemoDTO> demos = demoService.listar(null, null, null);
        Map<String, Long> conteo = demos.stream()
                .filter(d -> d.estadoActual() != null)
                .collect(Collectors.groupingBy(DemoDTO::estadoActual, Collectors.counting()));
        long total = demos.size();
        java.util.List<ResumenEstadoDTO> porEstado = estadoService.listar().stream()
                .map(CatalogoDTO::nombre)
                .map(e -> {
                    long n = conteo.getOrDefault(e, 0L);
                    return new ResumenEstadoDTO(e, n, total == 0 ? 0 : Math.round(n * 1000.0 / total) / 10.0);
                })
                .toList();
        long artistas = demos.stream().map(DemoDTO::idPersona).distinct().count();
        return new ReporteGlobalDTO(total, artistas, porEstado, LocalDateTime.now());
    }

    /** PDF con el resumen por estado y la tabla de demos (todos o solo los de un estado). */
    @Transactional(readOnly = true)
    public byte[] pdf(String estado) {
        ReporteGlobalDTO global = global();
        java.util.List<DemoDTO> demos = demoService.listar(estado, null, null);

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.LETTER.rotate(), 36, 36, 36, 36);
        PdfWriter.getInstance(doc, salida);
        doc.open();

        Font marca = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, ACENTO);
        Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, OSCURO);
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 9, OSCURO);
        Font encabezado = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);

        doc.add(new Paragraph("MINIMUSIC RCRDS", marca));
        doc.add(new Paragraph("Reporte de demos" + (estado == null || estado.isBlank() ? "" : " - " + estado), titulo));
        doc.add(new Paragraph("Generado el " + global.generado().format(FECHA_HORA) + "  |  Total de demos: "
                + global.totalDemos() + "  |  Artistas: " + global.totalArtistas(), normal));
        doc.add(Chunk.NEWLINE);

        PdfPTable resumen = new PdfPTable(global.porEstado().size());
        resumen.setWidthPercentage(100);
        for (ResumenEstadoDTO r : global.porEstado()) {
            PdfPCell c = new PdfPCell(new Phrase(r.estado() + "\n" + r.total() + " (" + r.porcentaje() + "%)",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, OSCURO)));
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            c.setPadding(8);
            c.setBackgroundColor(new Color(243, 244, 246));
            resumen.addCell(c);
        }
        doc.add(resumen);
        doc.add(Chunk.NEWLINE);

        String[] columnas = {"#", "Demo", "Artista", "Genero", "Album", "Anio", "BPM", "Subido", "Estado", "Actualizado"};
        PdfPTable tabla = new PdfPTable(new float[]{0.4f, 2f, 1.6f, 1.1f, 1.5f, 0.6f, 0.6f, 1f, 1.1f, 1.3f});
        tabla.setWidthPercentage(100);
        tabla.setHeaderRows(1);
        for (String col : columnas) {
            PdfPCell c = new PdfPCell(new Phrase(col, encabezado));
            c.setBackgroundColor(OSCURO);
            c.setPadding(5);
            tabla.addCell(c);
        }
        Function<Object, String> v = o -> o == null ? "-" : o.toString();
        for (DemoDTO d : demos) {
            for (String valor : new String[]{v.apply(d.idDemo()), d.nombreDemo(), d.artista(), d.genero(),
                    v.apply(d.album()), v.apply(d.anio()), v.apply(d.bpm()), v.apply(d.fechaSubida()),
                    v.apply(d.estadoActual()),
                    d.ultimaActualizacion() == null ? "-" : d.ultimaActualizacion().format(FECHA_HORA)}) {
                PdfPCell c = new PdfPCell(new Phrase(valor, normal));
                c.setPadding(4);
                tabla.addCell(c);
            }
        }
        if (demos.isEmpty()) {
            PdfPCell c = new PdfPCell(new Phrase("No hay demos con ese estado", normal));
            c.setColspan(columnas.length);
            c.setPadding(8);
            tabla.addCell(c);
        }
        doc.add(tabla);
        doc.close();
        return salida.toByteArray();
    }
}

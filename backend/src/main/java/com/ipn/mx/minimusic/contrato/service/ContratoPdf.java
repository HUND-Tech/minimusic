package com.ipn.mx.minimusic.contrato.service;

import com.ipn.mx.minimusic.demo.domain.Demo;
import com.ipn.mx.minimusic.persona.domain.Persona;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Genera con OpenPDF el contrato de grabacion de un demo aprobado.
 */
@Component
public class ContratoPdf {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.of("es", "MX"));
    private static final Color OSCURO = new Color(17, 24, 39);
    private static final Color ACENTO = new Color(245, 158, 11);

    public byte[] generar(Demo demo, Persona artista) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.LETTER, 60, 60, 60, 60);
        PdfWriter.getInstance(doc, salida);
        doc.open();

        Font marca = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, ACENTO);
        Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, OSCURO);
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 11, OSCURO);
        Font negrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, OSCURO);

        doc.add(new Paragraph("MINIMUSIC RCRDS", marca));
        Paragraph t = new Paragraph("Contrato de grabacion y distribucion", titulo);
        t.setSpacingAfter(4);
        doc.add(t);
        doc.add(new Paragraph("Folio CTR-" + demo.getIdDemo() + " · Emitido el " + LocalDate.now().format(FECHA), normal));
        doc.add(Chunk.NEWLINE);

        doc.add(new Paragraph("""
                Contrato que celebran, por una parte, MiniMusic RCRDS ("el Sello") y, por la otra, %s ("el Artista"), \
                conocido artisticamente como %s, respecto de la obra musical que se describe a continuacion, \
                la cual fue evaluada y aprobada por el departamento de Artistas y Repertorio (A&R)."""
                .formatted(artista.getNombreCompleto(), artista.getNombreVisible()), normal));
        doc.add(Chunk.NEWLINE);

        PdfPTable tabla = new PdfPTable(new float[]{1.2f, 2.8f});
        tabla.setWidthPercentage(100);
        fila(tabla, "Obra", demo.getNombreDemo(), negrita, normal);
        fila(tabla, "Album", valor(demo.getAlbum()), negrita, normal);
        fila(tabla, "Genero", demo.getGenero().getNombreGenero(), negrita, normal);
        fila(tabla, "Anio de produccion", String.valueOf(demo.getAnio()), negrita, normal);
        fila(tabla, "Tempo", demo.getBpm() == null ? "-" : demo.getBpm() + " BPM", negrita, normal);
        fila(tabla, "Correo del artista", artista.getEmail(), negrita, normal);
        doc.add(tabla);
        doc.add(Chunk.NEWLINE);

        doc.add(new Paragraph("Clausulas", negrita));
        String[] clausulas = {
                "El Artista declara ser el autor y titular de los derechos de la obra descrita.",
                "El Sello se compromete a producir, masterizar y distribuir la obra en plataformas digitales.",
                "Las regalias netas se repartiran 50% para el Artista y 50% para el Sello.",
                "La vigencia del presente contrato es de dos anios a partir de su firma.",
                "El contrato surte efectos cuando el Artista sube a la plataforma la version firmada."
        };
        List lista = new List(List.ORDERED);
        for (String c : clausulas) {
            lista.add(new ListItem(c, normal));
        }
        doc.add(lista);
        doc.add(new Paragraph("\n\n\n"));

        PdfPTable firmas = new PdfPTable(2);
        firmas.setWidthPercentage(100);
        firmas.addCell(firma("Por el Sello\nDepartamento de A&R", normal));
        firmas.addCell(firma("El Artista\n" + artista.getNombreCompleto(), normal));
        doc.add(firmas);

        doc.close();
        return salida.toByteArray();
    }

    private static void fila(PdfPTable tabla, String etiqueta, String valor, Font fEtiqueta, Font fValor) {
        PdfPCell c1 = new PdfPCell(new Phrase(etiqueta, fEtiqueta));
        c1.setBackgroundColor(new Color(243, 244, 246));
        c1.setPadding(6);
        PdfPCell c2 = new PdfPCell(new Phrase(valor, fValor));
        c2.setPadding(6);
        tabla.addCell(c1);
        tabla.addCell(c2);
    }

    private static PdfPCell firma(String texto, Font f) {
        PdfPCell c = new PdfPCell(new Phrase("______________________________\n" + texto, f));
        c.setBorder(Rectangle.NO_BORDER);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        return c;
    }

    private static String valor(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}

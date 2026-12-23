package com.example.libreria.service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import com.example.libreria.model.Libro;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

@Service
public class ReportePdfService {

    public byte[] generarReporteLibros(List<Libro> libros) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);

        document.open();
        document.add(new Paragraph("Reporte de Libros, Autores y Categorias"));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(4);
        table.addCell("ID");
        table.addCell("Titulo");
        table.addCell("Autor");
        table.addCell("Categorias");

        for (Libro libro : libros) {
            String autorNombre = libro.getAutor() != null ? libro.getAutor().getNombre() : "Sin autor";
            String categoriasTexto = libro.getCategorias().isEmpty()
                    ? "Sin categoria"
                    : libro.getCategorias().stream()
                            .map(c -> c.getNombre())
                            .collect(Collectors.joining(", "));

            table.addCell(String.valueOf(libro.getId()));
            table.addCell(libro.getTitulo());
            table.addCell(autorNombre);
            table.addCell(categoriasTexto);
        }

        document.add(table);
        document.close();
        return out.toByteArray();
    }
}
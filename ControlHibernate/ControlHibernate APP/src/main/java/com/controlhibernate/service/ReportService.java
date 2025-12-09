package com.controlhibernate.service;

import com.controlhibernate.model.TimeEntry;
import com.controlhibernate.persistence.TimeEntryRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportService {
    private final TimeEntryRepository repository;
    private final DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public ReportService(TimeEntryRepository repository) {
        this.repository = repository;
    }

    public Path generate(LocalDate from, LocalDate to) throws IOException, DocumentException {
        List<TimeEntry> entries = repository.findByDateRange(from, to);
        // Guardamos en la carpeta Descargas del usuario
        String home = System.getProperty("user.home");
        Path dir = Paths.get(home, "Downloads");
        Files.createDirectories(dir);
        String fileName = "reporte_fichajes_" + from + "_a_" + to + ".pdf";
        Path out = dir.resolve(fileName);

        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, Files.newOutputStream(out));
        doc.open();

        doc.add(new Paragraph("Reporte de fichajes"));
        doc.add(new Paragraph("Rango: " + from + " a " + to));
        doc.add(new Paragraph("Total fichajes: " + entries.size()));
        doc.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(100);
        addHeader(table, "Persona", "Fecha", "Hora entrada", "Hora salida", "Minutos", "Clima", "Debe entrar", "Puntualidad");

        for (TimeEntry te : entries) {
            table.addCell(nullToEmpty(te.getPerson()));
            table.addCell(te.getDate() != null ? te.getDate().format(dateFmt) : "");
            table.addCell(te.getEntryTime() != null ? te.getEntryTime().toString() : "");
            table.addCell(te.getExitTime() != null ? te.getExitTime().toString() : "");
            table.addCell(String.valueOf(te.getDurationMinutes()));
            table.addCell(nullToEmpty(te.getWeatherDescription()));
            table.addCell(te.getExpectedEntryTime() != null ? te.getExpectedEntryTime().toString() : "");
            boolean onTime = te.getEntryTime() != null && te.getExpectedEntryTime() != null && !te.getEntryTime().isAfter(te.getExpectedEntryTime());
            table.addCell(te.getEntryTime() == null ? "N/A" : (onTime ? "A tiempo" : "Tarde"));
        }

        doc.add(table);
        doc.close();
        return out.toAbsolutePath();
    }

    private void addHeader(PdfPTable table, String... headers) {
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h));
            table.addCell(cell);
        }
    }

    private String nullToEmpty(String v) {
        return v == null ? "" : v;
    }
}

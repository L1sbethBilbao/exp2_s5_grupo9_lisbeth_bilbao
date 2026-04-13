package com.duoc.backend.invoice;

import com.duoc.backend.care.Care;
import com.duoc.backend.medication.Medication;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class InvoicePdfService {

    public byte[] buildPdf(Invoice invoice) throws Exception {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdfDocument = new PdfDocument(writer);
            Document document = new Document(pdfDocument);

            Paragraph title = new Paragraph("Veterinaria Mi Mascota")
                    .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
                    .setFontSize(24)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);
            document.add(new Paragraph("\n"));

            document.add(new Paragraph("Factura ID: " + invoice.getId()));
            document.add(new Paragraph("Paciente: " + invoice.getPatientName()));
            document.add(new Paragraph("Fecha: " + invoice.getDate()));
            document.add(new Paragraph("\n"));

            Table table = new Table(2);
            table.setWidth(UnitValue.createPercentValue(100));
            table.addCell("Descripción");
            table.addCell("Costo");

            List<Care> cares = invoice.getCares() != null ? invoice.getCares() : List.of();
            for (Care care : cares) {
                table.addCell(care.getName());
                table.addCell("$" + care.getCost());
            }

            List<Medication> medications = invoice.getMedications() != null ? invoice.getMedications() : List.of();
            for (Medication medication : medications) {
                table.addCell(medication.getName());
                table.addCell("$" + medication.getCost());
            }

            document.add(table);
            document.add(new Paragraph("\nTotal: $" + invoice.getTotalCost()));
            document.close();

            return out.toByteArray();
        }
    }
}

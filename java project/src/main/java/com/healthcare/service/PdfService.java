package com.healthcare.service;

import com.healthcare.model.Bill;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.format.DateTimeFormatter;

@Service
public class PdfService {

    @Value("${app.pdf.storage.path}")
    private String pdfStoragePath;

    public String generateBillPdf(Bill bill) throws FileNotFoundException {
        // Create directory if it doesn't exist
        File directory = new File(pdfStoragePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Generate unique filename
        String filename = "bill_" + bill.getId() + "_" + System.currentTimeMillis() + ".pdf";
        String filepath = pdfStoragePath + File.separator + filename;

        // Create PDF
        PdfWriter writer = new PdfWriter(filepath);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);

        // Add header
        Paragraph header = new Paragraph("HEALTHCARE MANAGEMENT SYSTEM")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER);
        document.add(header);

        Paragraph billTitle = new Paragraph("BILL RECEIPT")
                .setFontSize(16)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(billTitle);

        // Add bill details
        Table table = new Table(2);
        table.setWidth(400);

        addTableRow(table, "Bill ID:", bill.getId().toString());
        addTableRow(table, "Patient Name:", bill.getPatient().getName());
        addTableRow(table, "Bill Type:", bill.getBillType());
        addTableRow(table, "Amount:", "$" + bill.getAmount().toString());
        addTableRow(table, "Date:", bill.getBillDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        addTableRow(table, "Status:", bill.getStatus());

        if (bill.getAppointment() != null) {
            addTableRow(table, "Doctor:", bill.getAppointment().getDoctor().getName());
            addTableRow(table, "Appointment Date:", 
                bill.getAppointment().getAppointmentDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        }

        if (bill.getLabTest() != null) {
            addTableRow(table, "Test Name:", bill.getLabTest().getTestName());
        }

        document.add(table);

        // Add footer
        Paragraph footer = new Paragraph("\n\nThank you for choosing our healthcare services!")
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(30);
        document.add(footer);

        document.close();

        return filepath;
    }

    private void addTableRow(Table table, String label, String value) {
        table.addCell(new Paragraph(label).setBold());
        table.addCell(new Paragraph(value));
    }
}

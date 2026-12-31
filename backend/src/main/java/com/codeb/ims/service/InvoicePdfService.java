package com.codeb.ims.service;

import com.codeb.ims.model.Invoice;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Service
public class InvoicePdfService {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public byte[] generate(Invoice invoice) throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                float y = 770;
                y = writeLine(content, "CODE-B  |  TAX INVOICE", y, 18);
                y -= 6;
                y = writeLine(content, "Invoice No: " + text(invoice.getInvoiceNumber()), y, 12);
                y = writeLine(content, "Invoice Date: " + date(invoice.getInvoiceDate()), y, 10);
                y = writeLine(content, "Estimate ID: " + text(invoice.getEstimateId()), y, 10);
                y = writeLine(content, "Company: " + text(invoice.getCompanyName()), y, 10);
                y = writeLine(content, "Chain ID: " + text(invoice.getChainId()), y, 10);
                y = writeLine(content, "GSTIN: " + text(invoice.getGstnNo()), y, 10);
                y -= 8;
                y = writeLine(content, "Service: " + text(invoice.getServiceDetails()), y, 11);
                y = writeLine(content, "Quantity: " + text(invoice.getQty()), y, 10);
                y = writeLine(content, "Cost per quantity: INR " + money(invoice.getCostPerQty()), y, 10);
                y = writeLine(content, "Amount payable: INR " + money(invoice.getAmountPayable()), y, 10);
                y = writeLine(content, "Amount paid: INR " + money(invoice.getAmountPaid()), y, 10);
                y = writeLine(content, "Balance: INR " + money(invoice.getBalance()), y, 10);
                y = writeLine(content, "Date of payment: " + dateTime(invoice), y, 10);
                y = writeLine(content, "Date of service: " + date(invoice.getDateOfService()), y, 10);
                y = writeWrapped(content, "Delivery details: " + text(invoice.getDeliveryDetails()), y, 10);
                writeWrapped(content, "Email: " + text(invoice.getEmailId()), y, 10);
            }

            document.save(output);
            return output.toByteArray();
        }
    }

    private float writeWrapped(PDPageContentStream content, String value, float y, float fontSize)
            throws IOException {
        String remaining = ascii(value);
        while (remaining.length() > 88) {
            int split = remaining.lastIndexOf(' ', 88);
            if (split < 1) {
                split = 88;
            }
            y = writeLine(content, remaining.substring(0, split), y, fontSize);
            remaining = remaining.substring(split).trim();
        }
        return writeLine(content, remaining, y, fontSize);
    }

    private float writeLine(PDPageContentStream content, String value, float y, float fontSize)
            throws IOException {
        content.beginText();
        content.setFont(PDType1Font.HELVETICA, fontSize);
        content.newLineAtOffset(50, y);
        content.showText(ascii(value));
        content.endText();
        return y - 18;
    }

    private String ascii(String value) {
        return value == null ? "—" : value.replaceAll("[^\\x20-\\x7E]", "?");
    }

    private String text(Object value) {
        return value == null ? "—" : value.toString();
    }

    private String date(java.time.LocalDate value) {
        return value == null ? "—" : DATE_FORMAT.format(value);
    }

    private String dateTime(Invoice invoice) {
        return invoice.getDateOfPayment() == null
                ? "—"
                : DATE_FORMAT.format(invoice.getDateOfPayment().toLocalDate());
    }

    private String money(java.math.BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }
}

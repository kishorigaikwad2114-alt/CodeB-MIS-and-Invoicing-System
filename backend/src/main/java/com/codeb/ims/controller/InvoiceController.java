package com.codeb.ims.controller;

import com.codeb.ims.dto.GroupStatusRequest;
import com.codeb.ims.dto.InvoiceGenerationRequest;
import com.codeb.ims.dto.InvoiceGenerationResponse;
import com.codeb.ims.model.Invoice;
import com.codeb.ims.repository.InvoiceRepository;
import com.codeb.ims.service.InvoiceEmailService;
import com.codeb.ims.service.InvoiceGenerationService;
import com.codeb.ims.service.InvoicePdfService;
import jakarta.validation.Valid;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {
    private final InvoiceRepository invoiceRepository;
    private final InvoiceGenerationService generationService;
    private final InvoicePdfService pdfService;
    private final InvoiceEmailService emailService;

    public InvoiceController(
            InvoiceRepository invoiceRepository,
            InvoiceGenerationService generationService,
            InvoicePdfService pdfService,
            InvoiceEmailService emailService) {
        this.invoiceRepository = invoiceRepository;
        this.generationService = generationService;
        this.pdfService = pdfService;
        this.emailService = emailService;
    }

    @GetMapping
    public List<Invoice> all() {
        return invoiceRepository.findAllByOrderByInvoiceIdDesc();
    }

    @GetMapping("/{id}")
    public Invoice getById(@PathVariable Long id) {
        return findInvoice(id);
    }

    @PostMapping("/from-estimate/{estimateId}")
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceGenerationResponse generate(
            @PathVariable Long estimateId, @Valid @RequestBody InvoiceGenerationRequest request) throws IOException {
        Invoice invoice = generationService.generate(estimateId, request);
        byte[] pdf = pdfService.generate(invoice);
        InvoiceEmailService.DeliveryResult emailResult = emailService.send(invoice, pdf);
        return new InvoiceGenerationResponse(invoice, emailResult.sent(), emailResult.message());
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<ByteArrayResource> downloadPdf(@PathVariable Long id) throws IOException {
        Invoice invoice = findInvoice(id);
        byte[] pdf = pdfService.generate(invoice);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(invoice.getInvoiceNumber() + ".pdf")
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdf.length)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(new ByteArrayResource(pdf));
    }

    @PostMapping("/{id}/email")
    public InvoiceGenerationResponse resendEmail(@PathVariable Long id) throws IOException {
        Invoice invoice = findInvoice(id);
        if (!invoice.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inactive invoices cannot be emailed.");
        }
        byte[] pdf = pdfService.generate(invoice);
        InvoiceEmailService.DeliveryResult result = emailService.send(invoice, pdf);
        return new InvoiceGenerationResponse(invoice, result.sent(), result.message());
    }

    @PutMapping("/{id}")
    public Invoice updateEmail(
            @PathVariable Long id, @Valid @RequestBody InvoiceGenerationRequest request) {
        Invoice invoice = findInvoice(id);
        invoice.setEmailId(request.emailId().trim());
        return invoiceRepository.save(invoice);
    }

    @PutMapping("/{id}/status")
    public Invoice updateStatus(
            @PathVariable Long id, @Valid @RequestBody GroupStatusRequest request) {
        Invoice invoice = findInvoice(id);
        invoice.setActive(request.active());
        return invoiceRepository.save(invoice);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        Invoice invoice = findInvoice(id);
        invoice.setActive(false);
        invoiceRepository.save(invoice);
    }

    private Invoice findInvoice(Long id) {
        return invoiceRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found."));
    }
}

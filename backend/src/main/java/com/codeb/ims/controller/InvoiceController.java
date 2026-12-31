package com.codeb.ims.controller;

import com.codeb.ims.model.Invoice;
import com.codeb.ims.repository.InvoiceRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceRepository repo;

    public InvoiceController(InvoiceRepository r) {
        repo = r;
    }

    // Get all invoices
    @GetMapping
    public List<Invoice> all() {
        return repo.findAll();
    }

    // Get invoice by ID
    @GetMapping("/{id}")
    public Invoice getById(@PathVariable Long id) {
        return repo.findById(id).orElseThrow();
    }

    // Create invoice
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Invoice create(@RequestBody Invoice invoice) {

        if (invoice.getSubtotal() != null &&
            invoice.getGstAmount() != null) {

            invoice.setTotalAmount(
                invoice.getSubtotal().add(invoice.getGstAmount())
            );
        }

        if (invoice.getStatus() == null ||
            invoice.getStatus().isBlank()) {

            invoice.setStatus("UNPAID");
        }

        return repo.save(invoice);
    }

    // Update invoice
    @PutMapping("/{id}")
    public Invoice update(
            @PathVariable Long id,
            @RequestBody Invoice invoice) {

        Invoice existing = repo.findById(id).orElseThrow();

        existing.setDueDate(invoice.getDueDate());
        existing.setStatus(invoice.getStatus());

        return repo.save(existing);
    }
}
package com.codeb.ims.dto;

import com.codeb.ims.model.Invoice;

public record InvoiceGenerationResponse(Invoice invoice, boolean emailSent, String message) {
}

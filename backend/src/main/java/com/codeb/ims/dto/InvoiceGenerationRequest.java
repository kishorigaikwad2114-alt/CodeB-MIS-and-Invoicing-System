package com.codeb.ims.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InvoiceGenerationRequest(
        @NotBlank(message = "Email address is required.")
        @Email(message = "Enter a valid email address.")
        @Size(max = 50, message = "Email address must be 50 characters or fewer.")
        String emailId) {
}

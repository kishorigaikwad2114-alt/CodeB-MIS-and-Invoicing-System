package com.codeb.ims.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ChainRequest(
        @NotBlank(message = "Company name is required.")
        @Size(max = 255, message = "Company name must be 255 characters or fewer.")
        String companyName,
        @NotBlank(message = "GSTN is required.")
        @Pattern(regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][A-Z0-9]Z[A-Z0-9]$",
                message = "Enter a valid 15-character GSTIN.")
        String gstnNo,
        @NotNull(message = "Select a group.")
        @Positive(message = "Select a valid group.")
        Long groupId) {
}

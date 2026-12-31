package com.codeb.ims.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BrandRequest(
        @NotBlank(message = "Brand name is required.")
        @Size(max = 50, message = "Brand name must be 50 characters or fewer.")
        String brandName,
        @NotNull(message = "Select a company.")
        @Positive(message = "Select a valid company.")
        Long chainId) {
}

package com.codeb.ims.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SubzoneRequest(
        @NotBlank(message = "Zone name is required.")
        @Size(max = 50, message = "Zone name must be 50 characters or fewer.")
        String subzoneName,
        @NotNull(message = "Select a brand.")
        @Positive(message = "Select a valid brand.")
        Long brandId) {
}

package com.codeb.ims.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EstimateRequest(
        @NotNull(message = "Select a group.")
        @Positive(message = "Select a valid group.")
        Long groupId,
        @NotNull(message = "Select a company.")
        @Positive(message = "Select a valid company.")
        Long chainId,
        @NotNull(message = "Select a brand.")
        @Positive(message = "Select a valid brand.")
        Long brandId,
        @NotNull(message = "Select a zone.")
        @Positive(message = "Select a valid zone.")
        Long subzoneId,
        @NotBlank(message = "Service details are required.")
        @Size(max = 100, message = "Service details must be 100 characters or fewer.")
        String service,
        @NotNull(message = "Quantity is required.")
        @Positive(message = "Quantity must be greater than zero.")
        Integer qty,
        @NotNull(message = "Cost per unit is required.")
        @DecimalMin(value = "0.00", message = "Cost per unit cannot be negative.")
        @Digits(integer = 10, fraction = 2, message = "Cost per unit supports up to 2 decimal places.")
        BigDecimal costPerUnit,
        @NotNull(message = "Expected delivery date is required.")
        LocalDate deliveryDate,
        @Size(max = 100, message = "Delivery details must be 100 characters or fewer.")
        String deliveryDetails) {
}

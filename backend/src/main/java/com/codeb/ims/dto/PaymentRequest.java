package com.codeb.ims.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentRequest(
        Long invoiceId,
        Long estimateId,
        @NotNull(message = "Payment amount is required.")
        @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero.")
        @Digits(integer = 10, fraction = 2, message = "Payment amount supports up to 2 decimal places.")
        BigDecimal amount,
        @NotNull(message = "Payment date is required.")
        @PastOrPresent(message = "Payment date cannot be in the future.")
        LocalDate paymentDate,
        @Size(max = 40, message = "Payment method must be 40 characters or fewer.")
        String paymentMethod,
        @Size(max = 100, message = "Reference number must be 100 characters or fewer.")
        String referenceNumber,
        String status) {
}

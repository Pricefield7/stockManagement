package com.stockmanagement.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PaymentRequest(
        @NotNull @DecimalMin(value = "0.01", message = "Payment must be greater than zero")
        @Digits(integer = 10, fraction = 2, message = "Payment supports up to 2 decimal places")
        BigDecimal amount
) {}

package com.stockmanagement.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record InvoiceLineRequest(
        @NotNull @Positive Long inventoryId,
        @NotNull @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
        @Digits(integer = 9, fraction = 3, message = "Quantity supports up to 3 decimal places")
        BigDecimal quantity,
        @NotNull @DecimalMin(value = "0.00", message = "Unit price cannot be negative")
        @Digits(integer = 10, fraction = 2, message = "Unit price supports up to 2 decimal places")
        BigDecimal unitPrice
) {}

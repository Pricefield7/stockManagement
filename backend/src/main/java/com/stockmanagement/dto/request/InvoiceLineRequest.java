package com.stockmanagement.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record InvoiceLineRequest(
        @NotNull @Positive Long inventoryId,
        @NotNull @DecimalMin(value = "0.001", message = "Quantity must be greater than zero") BigDecimal quantity,
        @NotNull @DecimalMin(value = "0.00", message = "Unit price cannot be negative") BigDecimal unitPrice
) {}

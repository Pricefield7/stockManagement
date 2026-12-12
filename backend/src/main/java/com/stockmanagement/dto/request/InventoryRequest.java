package com.stockmanagement.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record InventoryRequest(
        @NotBlank(message = "Item code is required")
        @Pattern(regexp = "(?i)^\\s*[A-Z]{2}[0-9]{3}\\s*$", message = "Item code must contain two letters followed by three digits")
        String itemCode,
        @NotBlank(message = "Item name is required")
        @Size(max = 150, message = "Item name must not exceed 150 characters")
        String name,
        @Size(max = 5000, message = "Description is too long")
        String description,
        @Size(max = 30, message = "Unit must not exceed 30 characters")
        String unit,
        @DecimalMin(value = "0.0", message = "Minimum stock cannot be negative")
        @Digits(integer = 9, fraction = 3, message = "Minimum stock supports up to 3 decimal places")
        BigDecimal minimumStock
) {}

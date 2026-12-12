package com.stockmanagement.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InvoiceRequest(
        @NotBlank @Size(max = 100) String invoiceNumber,
        @NotNull @Positive Long vendorId,
        @NotNull LocalDate invoiceDate,
        @NotNull @DecimalMin("0.00") BigDecimal discount,
        @NotNull @DecimalMin("0.00") BigDecimal freightCharges,
        @NotNull @DecimalMin("0.00") BigDecimal gstAmount,
        @NotNull @DecimalMin("0.00") BigDecimal amountPaid,
        @NotEmpty List<@Valid InvoiceLineRequest> items
) {}

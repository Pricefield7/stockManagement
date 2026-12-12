package com.stockmanagement.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InvoiceResponse(Long id, String invoiceNumber, Long vendorId, String vendorName,
                              LocalDate invoiceDate, BigDecimal subtotal, BigDecimal discount,
                              BigDecimal freightCharges, BigDecimal gstAmount, BigDecimal grandTotal,
                              String paymentStatus, BigDecimal amountPaid, Long createdById,
                              String createdByName, LocalDateTime updatedAt) {}

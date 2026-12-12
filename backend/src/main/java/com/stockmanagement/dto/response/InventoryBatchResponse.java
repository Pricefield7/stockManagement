package com.stockmanagement.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InventoryBatchResponse(Long id, Long inventoryId, LocalDate batchDate,
                                     BigDecimal unitPrice, BigDecimal currentStock) {}

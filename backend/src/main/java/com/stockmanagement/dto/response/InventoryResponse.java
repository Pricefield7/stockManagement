package com.stockmanagement.dto.response;

import java.math.BigDecimal;

public record InventoryResponse(
        Long id,
        String itemCode,
        String name,
        String description,
        String unit,
        BigDecimal minimumStock,
        BigDecimal currentStock,
        boolean lowStock
) {}

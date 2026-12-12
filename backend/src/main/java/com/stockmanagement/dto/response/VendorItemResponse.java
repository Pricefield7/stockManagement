package com.stockmanagement.dto.response;

import java.math.BigDecimal;

public record VendorItemResponse(Long id, Long vendorId, String vendorName, Long inventoryId,
                                 String itemCode, String itemName, String vendorItemCode,
                                 BigDecimal price) {}

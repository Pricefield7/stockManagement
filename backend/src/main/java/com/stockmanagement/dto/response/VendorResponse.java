package com.stockmanagement.dto.response;

/**
 * Vendor API representation. Bank account numbers are masked in responses.
 */
public record VendorResponse(
        Long id,
        String name,
        String phone,
        String email,
        String address,
        String gstNumber,
        String bankName,
        String accountNumberMasked
) {}

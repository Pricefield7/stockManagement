package com.stockmanagement.dto.response;

/**
 * Data returned by vendor endpoints.
 * Persistence details remain inside the entity and repository layers.
 */
public record VendorResponse(
        Long id,
        String name,
        String phone,
        String email,
        String address,
        String gstNumber,
        String bankName,
        String accountNumber
) {
}

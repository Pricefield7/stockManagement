package com.stockmanagement.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data accepted by the vendor create and update endpoints.
 * Entity fields are deliberately not exposed as API input.
 */
public record VendorRequest(
        @NotBlank(message = "Vendor name is required")
        @Size(max = 150, message = "Vendor name must not exceed 150 characters")
        String name,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phone,

        @Email(message = "Email address must be valid")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,

        @Size(max = 5000, message = "Address must not exceed 5000 characters")
        String address,

        @Size(max = 20, message = "GST number must not exceed 20 characters")
        String gstNumber,

        @Size(max = 150, message = "Bank name must not exceed 150 characters")
        String bankName,

        @Size(max = 50, message = "Account number must not exceed 50 characters")
        String accountNumber
) {
}

package com.stockmanagement.service;

import com.stockmanagement.dto.request.VendorRequest;
import com.stockmanagement.dto.response.VendorResponse;
import com.stockmanagement.entity.Vendor;
import com.stockmanagement.exception.DuplicateResourceException;
import com.stockmanagement.exception.ResourceNotFoundException;
import com.stockmanagement.repository.VendorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;

    public VendorService(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    @Transactional
    public VendorResponse createVendor(VendorRequest request) {
        String gstNumber = normalizeGstNumber(request.gstNumber());
        validateUniqueGstNumber(gstNumber, null);

        Vendor vendor = new Vendor();
        applyRequest(vendor, request, gstNumber);
        return toResponse(vendorRepository.save(vendor));
    }

    @Transactional(readOnly = true)
    public List<VendorResponse> getAllVendors() {
        return vendorRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VendorResponse getVendorById(Long id) {
        return toResponse(findVendor(id));
    }

    @Transactional
    public VendorResponse updateVendor(Long id, VendorRequest request) {
        Vendor existingVendor = findVendor(id);
        String gstNumber = normalizeGstNumber(request.gstNumber());
        validateUniqueGstNumber(gstNumber, id);

        applyRequest(existingVendor, request, gstNumber);
        return toResponse(vendorRepository.save(existingVendor));
    }

    @Transactional
    public void deleteVendor(Long id) {
        Vendor vendor = findVendor(id);
        vendorRepository.delete(vendor);
    }

    private Vendor findVendor(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vendor not found with ID: " + id));
    }

    private void validateUniqueGstNumber(String gstNumber, Long currentVendorId) {
        if (gstNumber == null) {
            return;
        }

        boolean alreadyExists = currentVendorId == null
                ? vendorRepository.existsByGstNumberIgnoreCase(gstNumber)
                : vendorRepository.existsByGstNumberIgnoreCaseAndIdNot(
                        gstNumber, currentVendorId);

        if (alreadyExists) {
            throw new DuplicateResourceException(
                    "A vendor with GST number " + gstNumber + " already exists.");
        }
    }

    private void applyRequest(Vendor vendor, VendorRequest request, String gstNumber) {
        vendor.setName(request.name().trim());
        vendor.setPhone(cleanOptional(request.phone()));
        vendor.setEmail(cleanOptional(request.email()));
        vendor.setAddress(cleanOptional(request.address()));
        vendor.setGstNumber(gstNumber);
        vendor.setBankName(cleanOptional(request.bankName()));
        vendor.setAccountNumber(cleanOptional(request.accountNumber()));
    }

    private String normalizeGstNumber(String value) {
        String cleaned = cleanOptional(value);
        return cleaned == null ? null : cleaned.toUpperCase(Locale.ROOT);
    }

    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private VendorResponse toResponse(Vendor vendor) {
        return new VendorResponse(
                vendor.getId(),
                vendor.getName(),
                vendor.getPhone(),
                vendor.getEmail(),
                vendor.getAddress(),
                vendor.getGstNumber(),
                vendor.getBankName(),
                vendor.getAccountNumber()
        );
    }
}

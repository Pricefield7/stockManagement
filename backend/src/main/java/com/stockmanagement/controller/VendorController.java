package com.stockmanagement.controller;

import com.stockmanagement.dto.request.VendorRequest;
import com.stockmanagement.dto.response.VendorResponse;
import com.stockmanagement.service.VendorService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendors")
@Validated
public class VendorController {

    private final VendorService vendorService;

    public VendorController(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    @PostMapping
    public ResponseEntity<VendorResponse> createVendor(
            @Valid @RequestBody VendorRequest request) {
        VendorResponse response = vendorService.createVendor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<VendorResponse> getAllVendors() {
        return vendorService.getAllVendors();
    }

    @GetMapping("/{id}")
    public VendorResponse getVendorById(@PathVariable @Positive Long id) {
        return vendorService.getVendorById(id);
    }

    @PutMapping("/{id}")
    public VendorResponse updateVendor(
            @PathVariable @Positive Long id,
            @Valid @RequestBody VendorRequest request) {
        return vendorService.updateVendor(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVendor(@PathVariable @Positive Long id) {
        vendorService.deleteVendor(id);
        return ResponseEntity.noContent().build();
    }
}

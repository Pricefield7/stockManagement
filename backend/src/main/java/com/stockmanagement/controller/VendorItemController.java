package com.stockmanagement.controller;

import com.stockmanagement.dto.request.VendorItemRequest;
import com.stockmanagement.dto.response.VendorItemResponse;
import com.stockmanagement.service.VendorItemService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendor-items")
public class VendorItemController {
    private final VendorItemService service;
    public VendorItemController(VendorItemService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<VendorItemResponse> create(@Valid @RequestBody VendorItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @GetMapping("/vendor/{vendorId}")
    public List<VendorItemResponse> getByVendor(@PathVariable @Positive Long vendorId) { return service.getByVendor(vendorId); }
    @GetMapping("/inventory/{inventoryId}")
    public List<VendorItemResponse> getByInventory(@PathVariable @Positive Long inventoryId) { return service.getByInventory(inventoryId); }
    @PutMapping("/{id}")
    public VendorItemResponse update(@PathVariable @Positive Long id, @Valid @RequestBody VendorItemRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}

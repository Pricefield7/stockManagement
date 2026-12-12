package com.stockmanagement.controller;

import com.stockmanagement.dto.request.InventoryRequest;
import com.stockmanagement.dto.response.InventoryResponse;
import com.stockmanagement.service.InventoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<InventoryResponse> create(@Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.create(request));
    }

    @GetMapping
    public List<InventoryResponse> getAll() { return inventoryService.getAll(); }

    @GetMapping("/low-stock")
    public List<InventoryResponse> getLowStock() { return inventoryService.getLowStock(); }

    @GetMapping("/{id}")
    public InventoryResponse getById(@PathVariable @Positive Long id) { return inventoryService.getById(id); }

    @PutMapping("/{id}")
    public InventoryResponse update(@PathVariable @Positive Long id, @Valid @RequestBody InventoryRequest request) {
        return inventoryService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        inventoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

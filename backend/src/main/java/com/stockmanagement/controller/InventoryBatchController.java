package com.stockmanagement.controller;

import com.stockmanagement.dto.response.InventoryBatchResponse;
import com.stockmanagement.service.InventoryBatchService;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory/{inventoryId}/batches")
public class InventoryBatchController {
    private final InventoryBatchService batchService;

    public InventoryBatchController(InventoryBatchService batchService) { this.batchService = batchService; }

    @GetMapping
    public List<InventoryBatchResponse> getBatches(@PathVariable @Positive Long inventoryId) {
        return batchService.getForInventory(inventoryId);
    }
}

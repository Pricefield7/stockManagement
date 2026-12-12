package com.stockmanagement.service;

import com.stockmanagement.dto.response.InventoryBatchResponse;
import com.stockmanagement.entity.InventoryBatch;
import com.stockmanagement.exception.ResourceNotFoundException;
import com.stockmanagement.repository.InventoryBatchRepository;
import com.stockmanagement.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryBatchService {
    private final InventoryRepository inventoryRepository;
    private final InventoryBatchRepository batchRepository;

    public InventoryBatchService(InventoryRepository inventoryRepository, InventoryBatchRepository batchRepository) {
        this.inventoryRepository = inventoryRepository;
        this.batchRepository = batchRepository;
    }

    @Transactional(readOnly = true)
    public List<InventoryBatchResponse> getForInventory(Long inventoryId) {
        if (!inventoryRepository.existsById(inventoryId)) {
            throw new ResourceNotFoundException("Inventory item not found: " + inventoryId);
        }
        return batchRepository.findAllByInventoryIdOrderByBatchDateAscIdAsc(inventoryId)
                .stream().map(this::toResponse).toList();
    }

    private InventoryBatchResponse toResponse(InventoryBatch batch) {
        return new InventoryBatchResponse(batch.getId(), batch.getInventory().getId(), batch.getBatchDate(),
                batch.getUnitPrice(), batch.getCurrentStock());
    }
}

package com.stockmanagement.service;

import com.stockmanagement.dto.request.InventoryRequest;
import com.stockmanagement.dto.response.InventoryResponse;
import com.stockmanagement.entity.Inventory;
import com.stockmanagement.exception.DuplicateResourceException;
import com.stockmanagement.exception.ResourceNotFoundException;
import com.stockmanagement.repository.InventoryBatchRepository;
import com.stockmanagement.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final InventoryBatchRepository batchRepository;

    public InventoryService(InventoryRepository inventoryRepository, InventoryBatchRepository batchRepository) {
        this.inventoryRepository = inventoryRepository;
        this.batchRepository = batchRepository;
    }

    @Transactional
    public InventoryResponse create(InventoryRequest request) {
        String code = normalizeCode(request.itemCode());
        if (inventoryRepository.existsByItemCode(code)) {
            throw new DuplicateResourceException("Item code already exists: " + code);
        }
        Inventory item = new Inventory();
        apply(item, request, code);
        return toResponse(inventoryRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> getAll() {
        return inventoryRepository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public InventoryResponse getById(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public InventoryResponse update(Long id, InventoryRequest request) {
        Inventory item = find(id);
        String code = normalizeCode(request.itemCode());
        if (inventoryRepository.existsByItemCodeAndIdNot(code, id)) {
            throw new DuplicateResourceException("Item code already exists: " + code);
        }
        apply(item, request, code);
        return toResponse(inventoryRepository.save(item));
    }

    @Transactional
    public void delete(Long id) {
        inventoryRepository.delete(find(id));
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStock() {
        return inventoryRepository.findAllByOrderByNameAsc().stream()
                .map(this::toResponse).filter(InventoryResponse::lowStock).toList();
    }

    private Inventory find(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found: " + id));
    }

    private void apply(Inventory item, InventoryRequest request, String code) {
        item.setItemCode(code);
        item.setName(request.name().trim());
        item.setDescription(clean(request.description()));
        item.setUnit(request.unit() == null || request.unit().isBlank() ? "piece" : request.unit().trim());
        item.setMinimumStock(request.minimumStock() == null ? BigDecimal.ZERO : request.minimumStock());
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private InventoryResponse toResponse(Inventory item) {
        BigDecimal stock = batchRepository.sumCurrentStockByInventoryId(item.getId());
        if (stock == null) stock = BigDecimal.ZERO;
        return new InventoryResponse(item.getId(), item.getItemCode(), item.getName(), item.getDescription(),
                item.getUnit(), item.getMinimumStock(), stock, stock.compareTo(item.getMinimumStock()) < 0);
    }
}

package com.stockmanagement.service;

import com.stockmanagement.dto.request.VendorItemRequest;
import com.stockmanagement.dto.response.VendorItemResponse;
import com.stockmanagement.entity.Inventory;
import com.stockmanagement.entity.Vendor;
import com.stockmanagement.entity.VendorItem;
import com.stockmanagement.exception.DuplicateResourceException;
import com.stockmanagement.exception.ResourceNotFoundException;
import com.stockmanagement.repository.InventoryRepository;
import com.stockmanagement.repository.VendorItemRepository;
import com.stockmanagement.repository.VendorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VendorItemService {
    private final VendorItemRepository vendorItemRepository;
    private final VendorRepository vendorRepository;
    private final InventoryRepository inventoryRepository;

    public VendorItemService(VendorItemRepository vendorItemRepository, VendorRepository vendorRepository,
                             InventoryRepository inventoryRepository) {
        this.vendorItemRepository = vendorItemRepository;
        this.vendorRepository = vendorRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public VendorItemResponse create(VendorItemRequest request) {
        Vendor vendor = findVendor(request.vendorId());
        Inventory inventory = findInventory(request.inventoryId());
        if (vendorItemRepository.existsByVendorIdAndInventoryId(vendor.getId(), inventory.getId())) {
            throw new DuplicateResourceException("This vendor is already associated with this inventory item.");
        }
        VendorItem item = new VendorItem();
        apply(item, vendor, inventory, request);
        return toResponse(vendorItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<VendorItemResponse> getByVendor(Long vendorId) {
        findVendor(vendorId);
        return vendorItemRepository.findAllByVendorIdOrderByIdAsc(vendorId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<VendorItemResponse> getByInventory(Long inventoryId) {
        findInventory(inventoryId);
        return vendorItemRepository.findAllByInventoryIdOrderByIdAsc(inventoryId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public VendorItemResponse update(Long id, VendorItemRequest request) {
        VendorItem item = vendorItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor-item association not found: " + id));
        Vendor vendor = findVendor(request.vendorId());
        Inventory inventory = findInventory(request.inventoryId());
        if (vendorItemRepository.existsByVendorIdAndInventoryIdAndIdNot(vendor.getId(), inventory.getId(), id)) {
            throw new DuplicateResourceException("This vendor is already associated with this inventory item.");
        }
        apply(item, vendor, inventory, request);
        return toResponse(vendorItemRepository.save(item));
    }

    @Transactional
    public void delete(Long id) {
        VendorItem item = vendorItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor-item association not found: " + id));
        vendorItemRepository.delete(item);
    }

    private Vendor findVendor(Long id) { return vendorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vendor not found: " + id)); }
    private Inventory findInventory(Long id) { return inventoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Inventory item not found: " + id)); }
    private void apply(VendorItem item, Vendor vendor, Inventory inventory, VendorItemRequest request) {
        item.setVendor(vendor); item.setInventory(inventory);
        item.setVendorItemCode(request.vendorItemCode() == null || request.vendorItemCode().isBlank() ? null : request.vendorItemCode().trim());
        item.setPrice(request.price());
    }
    private VendorItemResponse toResponse(VendorItem item) {
        return new VendorItemResponse(item.getId(), item.getVendor().getId(), item.getVendor().getName(),
                item.getInventory().getId(), item.getInventory().getItemCode(), item.getInventory().getName(),
                item.getVendorItemCode(), item.getPrice());
    }
}

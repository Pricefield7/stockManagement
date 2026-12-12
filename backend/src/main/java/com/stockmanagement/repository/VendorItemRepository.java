package com.stockmanagement.repository;

import com.stockmanagement.entity.VendorItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VendorItemRepository extends JpaRepository<VendorItem, Long> {
    boolean existsByVendorIdAndInventoryId(Long vendorId, Long inventoryId);
    boolean existsByVendorIdAndInventoryIdAndIdNot(Long vendorId, Long inventoryId, Long id);
    List<VendorItem> findAllByVendorIdOrderByIdAsc(Long vendorId);
    List<VendorItem> findAllByInventoryIdOrderByIdAsc(Long inventoryId);
}

package com.stockmanagement.repository;

import com.stockmanagement.entity.InventoryBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface InventoryBatchRepository extends JpaRepository<InventoryBatch, Long> {
    List<InventoryBatch> findAllByInventoryIdOrderByBatchDateAscIdAsc(Long inventoryId);

    Optional<InventoryBatch> findByInventoryIdAndUnitPrice(Long inventoryId, BigDecimal unitPrice);

    @Query("select coalesce(sum(b.currentStock), 0) from InventoryBatch b where b.inventory.id = :inventoryId")
    BigDecimal sumCurrentStockByInventoryId(@Param("inventoryId") Long inventoryId);
}

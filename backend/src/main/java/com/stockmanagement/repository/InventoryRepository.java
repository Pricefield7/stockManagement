package com.stockmanagement.repository;

import com.stockmanagement.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    boolean existsByItemCode(String itemCode);
    boolean existsByItemCodeAndIdNot(String itemCode, Long id);
    List<Inventory> findAllByOrderByNameAsc();
}

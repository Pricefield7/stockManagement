package com.stockmanagement.service;

import com.stockmanagement.dto.request.InventoryRequest;
import com.stockmanagement.dto.response.InventoryResponse;
import com.stockmanagement.entity.Inventory;
import com.stockmanagement.exception.DuplicateResourceException;
import com.stockmanagement.repository.InventoryBatchRepository;
import com.stockmanagement.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {
    @Mock InventoryRepository inventoryRepository;
    @Mock InventoryBatchRepository batchRepository;
    @InjectMocks InventoryService inventoryService;

    @Test
    void createNormalizesItemCodeAndUsesDefaultUnit() {
        when(inventoryRepository.existsByItemCode("PD001")).thenReturn(false);
        when(inventoryRepository.save(any(Inventory.class))).thenAnswer(invocation -> {
            Inventory item = invocation.getArgument(0); item.setId(1L); return item;
        });
        when(batchRepository.sumCurrentStockByInventoryId(1L)).thenReturn(BigDecimal.ZERO);

        InventoryResponse response = inventoryService.create(new InventoryRequest(
                "pd001", "Panel Board", null, null, BigDecimal.ZERO));

        assertEquals("PD001", response.itemCode());
        assertEquals("piece", response.unit());
        assertEquals(BigDecimal.ZERO, response.currentStock());
    }

    @Test
    void createRejectsDuplicateNormalizedItemCode() {
        when(inventoryRepository.existsByItemCode("PD001")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> inventoryService.create(
                new InventoryRequest("pd001", "Panel Board", null, null, BigDecimal.ZERO)));
        verify(inventoryRepository, never()).save(any(Inventory.class));
    }
}

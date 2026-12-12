package com.stockmanagement.service;

import com.stockmanagement.dto.request.InvoiceLineRequest;
import com.stockmanagement.dto.request.InvoiceRequest;
import com.stockmanagement.dto.response.InvoiceResponse;
import com.stockmanagement.entity.*;
import com.stockmanagement.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {
    @Mock InvoiceRepository invoiceRepository;
    @Mock VendorRepository vendorRepository;
    @Mock InventoryRepository inventoryRepository;
    @Mock InventoryBatchRepository batchRepository;
    @Mock VendorItemRepository vendorItemRepository;
    @Mock ClerkRepository clerkRepository;
    @InjectMocks InvoiceService invoiceService;

    @Test
    void createInvoiceUpdatesBatchVendorPriceAndCalculatesTotals() {
        Vendor vendor = new Vendor(); vendor.setId(2L); vendor.setName("Vendor A");
        Clerk clerk = new Clerk(); clerk.setId(3L); clerk.setName("Clerk A"); clerk.setUsername("clerk1");
        Inventory inventory = new Inventory(); inventory.setId(4L); inventory.setItemCode("PD001");
        when(vendorRepository.findById(2L)).thenReturn(Optional.of(vendor));
        when(clerkRepository.findByUsernameIgnoreCase("clerk1")).thenReturn(Optional.of(clerk));
        when(invoiceRepository.existsByVendorIdAndInvoiceNumber(2L, "INV-1")).thenReturn(false);
        when(inventoryRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(inventory));
        when(batchRepository.findByInventoryIdAndUnitPrice(4L, new BigDecimal("10.00"))).thenReturn(Optional.empty());
        when(vendorItemRepository.findByVendorIdAndInventoryId(2L, 4L)).thenReturn(Optional.empty());
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> {
            Invoice invoice = invocation.getArgument(0); invoice.setId(9L); return invoice;
        });

        InvoiceRequest request = new InvoiceRequest(" INV-1 ", 2L, LocalDate.of(2026, 12, 12),
                BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("18"), BigDecimal.ZERO,
                List.of(new InvoiceLineRequest(4L, new BigDecimal("2"), new BigDecimal("10"))));
        InvoiceResponse response = invoiceService.create(request, "clerk1");

        assertEquals(new BigDecimal("20.00"), response.subtotal());
        assertEquals(new BigDecimal("38.00"), response.grandTotal());
        assertEquals("CREDIT", response.paymentStatus());
        verify(batchRepository).save(argThat(batch -> batch.getCurrentStock().compareTo(new BigDecimal("2")) == 0));
        verify(vendorItemRepository).save(argThat(item -> item.getPrice().compareTo(new BigDecimal("10.00")) == 0));
    }
}

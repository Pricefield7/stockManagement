package com.stockmanagement.service;

import com.stockmanagement.dto.request.InvoiceLineRequest;
import com.stockmanagement.dto.request.InvoiceRequest;
import com.stockmanagement.dto.response.InvoiceResponse;
import com.stockmanagement.entity.*;
import com.stockmanagement.exception.DuplicateResourceException;
import com.stockmanagement.exception.ResourceNotFoundException;
import com.stockmanagement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InvoiceService {
    private final InvoiceRepository invoiceRepository;
    private final VendorRepository vendorRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryBatchRepository batchRepository;
    private final VendorItemRepository vendorItemRepository;
    private final ClerkRepository clerkRepository;

    public InvoiceService(InvoiceRepository invoiceRepository, VendorRepository vendorRepository,
                         InventoryRepository inventoryRepository, InventoryBatchRepository batchRepository,
                         VendorItemRepository vendorItemRepository, ClerkRepository clerkRepository) {
        this.invoiceRepository = invoiceRepository;
        this.vendorRepository = vendorRepository;
        this.inventoryRepository = inventoryRepository;
        this.batchRepository = batchRepository;
        this.vendorItemRepository = vendorItemRepository;
        this.clerkRepository = clerkRepository;
    }

    @Transactional
    public InvoiceResponse create(InvoiceRequest request, String username) {
        String invoiceNumber = request.invoiceNumber().trim();
        Vendor vendor = vendorRepository.findById(request.vendorId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found: " + request.vendorId()));
        Clerk clerk = clerkRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("Clerk account not found."));
        if (invoiceRepository.existsByVendorIdAndInvoiceNumber(vendor.getId(), invoiceNumber)) {
            throw new DuplicateResourceException("Invoice number already exists for this vendor.");
        }

        BigDecimal discount = money(request.discount());
        BigDecimal freight = money(request.freightCharges());
        BigDecimal gst = money(request.gstAmount());
        BigDecimal amountPaid = money(request.amountPaid());
        BigDecimal subtotal = request.items().stream().map(this::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        if (discount.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException("Discount cannot exceed invoice subtotal.");
        }
        BigDecimal grandTotal = subtotal.subtract(discount).add(freight).add(gst)
                .setScale(2, RoundingMode.HALF_UP);
        if (amountPaid.compareTo(grandTotal) > 0) {
            throw new IllegalArgumentException("Amount paid cannot exceed invoice total.");
        }

        for (InvoiceLineRequest line : request.items()) {
            Inventory inventory = inventoryRepository.findByIdForUpdate(line.inventoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found: " + line.inventoryId()));
            BigDecimal unitPrice = money(line.unitPrice());

            InventoryBatch batch = batchRepository.findByInventoryIdAndUnitPrice(inventory.getId(), unitPrice)
                    .orElseGet(() -> {
                        InventoryBatch created = new InventoryBatch();
                        created.setInventory(inventory);
                        created.setBatchDate(request.invoiceDate());
                        created.setUnitPrice(unitPrice);
                        created.setCurrentStock(BigDecimal.ZERO);
                        return created;
                    });
            batch.setCurrentStock(batch.getCurrentStock().add(line.quantity()));
            batchRepository.save(batch);

            VendorItem vendorItem = vendorItemRepository.findByVendorIdAndInventoryId(vendor.getId(), inventory.getId())
                    .orElseGet(() -> {
                        VendorItem created = new VendorItem();
                        created.setVendor(vendor);
                        created.setInventory(inventory);
                        return created;
                    });
            vendorItem.setPrice(unitPrice);
            vendorItemRepository.save(vendorItem);
        }

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setVendor(vendor);
        invoice.setInvoiceDate(request.invoiceDate());
        invoice.setSubtotal(subtotal);
        invoice.setDiscount(discount);
        invoice.setFreightCharges(freight);
        invoice.setGstAmount(gst);
        invoice.setGrandTotal(grandTotal);
        invoice.setAmountPaid(amountPaid);
        invoice.setPaymentStatus(paymentStatus(amountPaid, grandTotal));
        invoice.setCreatedBy(clerk);
        invoice.setUpdatedAt(LocalDateTime.now());
        return toResponse(invoiceRepository.save(invoice));
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> getAll() {
        return invoiceRepository.findAllByOrderByInvoiceDateDescIdDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getById(Long id) {
        return toResponse(findInvoice(id));
    }

    @Transactional
    public InvoiceResponse addPayment(Long id, BigDecimal amount) {
        Invoice invoice = findInvoice(id);
        BigDecimal paid = invoice.getAmountPaid().add(money(amount));
        if (paid.compareTo(invoice.getGrandTotal()) > 0) {
            throw new IllegalArgumentException("Payment would exceed the outstanding invoice balance.");
        }
        invoice.setAmountPaid(paid);
        invoice.setPaymentStatus(paymentStatus(paid, invoice.getGrandTotal()));
        invoice.setUpdatedAt(LocalDateTime.now());
        return toResponse(invoiceRepository.save(invoice));
    }

    private BigDecimal lineTotal(InvoiceLineRequest line) {
        return line.quantity().multiply(money(line.unitPrice())).setScale(2, RoundingMode.HALF_UP);
    }
    private BigDecimal money(BigDecimal value) { return value.setScale(2, RoundingMode.HALF_UP); }
    private String paymentStatus(BigDecimal paid, BigDecimal total) {
        if (paid.compareTo(BigDecimal.ZERO) == 0) return "CREDIT";
        if (paid.compareTo(total) == 0) return "CASH";
        return "PARTIAL";
    }
    private Invoice findInvoice(Long id) {
        return invoiceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + id));
    }
    private InvoiceResponse toResponse(Invoice invoice) {
        return new InvoiceResponse(invoice.getId(), invoice.getInvoiceNumber(), invoice.getVendor().getId(),
                invoice.getVendor().getName(), invoice.getInvoiceDate(), invoice.getSubtotal(), invoice.getDiscount(),
                invoice.getFreightCharges(), invoice.getGstAmount(), invoice.getGrandTotal(), invoice.getPaymentStatus(),
                invoice.getAmountPaid(), invoice.getCreatedBy().getId(), invoice.getCreatedBy().getName(), invoice.getUpdatedAt());
    }
}

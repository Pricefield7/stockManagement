package com.stockmanagement.repository;

import com.stockmanagement.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    boolean existsByVendorIdAndInvoiceNumber(Long vendorId, String invoiceNumber);
    List<Invoice> findAllByOrderByInvoiceDateDescIdDesc();
}

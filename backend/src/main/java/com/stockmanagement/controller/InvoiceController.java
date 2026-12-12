package com.stockmanagement.controller;

import com.stockmanagement.dto.request.InvoiceRequest;
import com.stockmanagement.dto.request.PaymentRequest;
import com.stockmanagement.dto.response.InvoiceResponse;
import com.stockmanagement.service.InvoiceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {
    private final InvoiceService invoiceService;
    public InvoiceController(InvoiceService invoiceService) { this.invoiceService = invoiceService; }

    @PostMapping
    public ResponseEntity<InvoiceResponse> create(@Valid @RequestBody InvoiceRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(invoiceService.create(request, principal.getName()));
    }
    @GetMapping
    public List<InvoiceResponse> getAll() { return invoiceService.getAll(); }
    @GetMapping("/{id}")
    public InvoiceResponse getById(@PathVariable @Positive Long id) { return invoiceService.getById(id); }
    @PostMapping("/{id}/payments")
    public InvoiceResponse addPayment(@PathVariable @Positive Long id, @Valid @RequestBody PaymentRequest request) {
        return invoiceService.addPayment(id, request.amount());
    }
}

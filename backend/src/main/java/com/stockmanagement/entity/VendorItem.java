package com.stockmanagement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "vendor_items", uniqueConstraints = @UniqueConstraint(name = "uq_vendor_inventory", columnNames = {"vendor_id", "inventory_id"}))
public class VendorItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inventory_id", nullable = false)
    private Inventory inventory;

    @Column(name = "vendor_item_code", length = 100)
    private String vendorItemCode;

    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
}

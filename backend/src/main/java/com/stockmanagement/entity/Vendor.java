package com.stockmanagement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table (name = "vendors")
public class Vendor {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
private String name;

@Column(name = "phone")
private String phone;

@Column(name = "email")
private String email;

@Column(name = "address", columnDefinition = "TEXT")
private String address;

@Column(name = "gst_number")
private String gstNumber;

@Column(name = "bank_name")
private String bankName;

@Column(name = "account_number")
private String accountNumber;
}

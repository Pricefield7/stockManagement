package com.stockmanagement.service;

import com.stockmanagement.entity.Vendor;
import com.stockmanagement.repository.VendorRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;

    public VendorService(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    public Vendor saveVendor(Vendor vendor) {
       return vendorRepository.save(vendor);
    }

    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }

    public Vendor getVendorById(Long id) {
        return vendorRepository.findById(id).orElse(null);
    }

    public Vendor updateVendor(Long id, Vendor updatedVendor) {

        Vendor existingVendor = getVendorById(id);

        existingVendor.setName(updatedVendor.getName());
        existingVendor.setPhone(updatedVendor.getPhone());
        existingVendor.setEmail(updatedVendor.getEmail());
        existingVendor.setAddress(updatedVendor.getAddress());
        existingVendor.setGstNumber(updatedVendor.getGstNumber());
        existingVendor.setBankName(updatedVendor.getBankName());
        existingVendor.setAccountNumber(updatedVendor.getAccountNumber());

        return vendorRepository.save(existingVendor);
    }

    public void deleteVendor(Long id) {
        vendorRepository.deleteById(id);
    }
}
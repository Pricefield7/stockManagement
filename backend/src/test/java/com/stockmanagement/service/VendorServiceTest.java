package com.stockmanagement.service;

import com.stockmanagement.dto.request.VendorRequest;
import com.stockmanagement.dto.response.VendorResponse;
import com.stockmanagement.entity.Vendor;
import com.stockmanagement.exception.DuplicateResourceException;
import com.stockmanagement.exception.ResourceNotFoundException;
import com.stockmanagement.repository.VendorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendorServiceTest {

    @Mock
    private VendorRepository vendorRepository;

    @InjectMocks
    private VendorService vendorService;

    @Test
    void createVendorSavesEntityAndReturnsResponse() {
        VendorRequest request = request("  ABC Electricals  ");
        when(vendorRepository.save(any(Vendor.class))).thenAnswer(invocation -> {
            Vendor vendor = invocation.getArgument(0);
            vendor.setId(1L);
            return vendor;
        });

        VendorResponse response = vendorService.createVendor(request);

        assertEquals(1L, response.id());
        assertEquals("ABC Electricals", response.name());
        verify(vendorRepository).save(any(Vendor.class));
    }

    @Test
    void createVendorRejectsDuplicateGstNumber() {
        when(vendorRepository.existsByGstNumberIgnoreCase("GST123")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> vendorService.createVendor(request("ABC Electricals")));

        verify(vendorRepository, never()).save(any(Vendor.class));
    }

    @Test
    void updateVendorRejectsGstNumberUsedByAnotherVendor() {
        Vendor existing = vendor(1L, "Current vendor");
        when(vendorRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(vendorRepository.existsByGstNumberIgnoreCaseAndIdNot("GST123", 1L))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> vendorService.updateVendor(1L, request("Updated vendor")));

        verify(vendorRepository, never()).save(any(Vendor.class));
    }

    @Test
    void getAllVendorsReturnsResponseDtos() {
        Vendor vendor = vendor(1L, "ABC Electricals");
        when(vendorRepository.findAll()).thenReturn(List.of(vendor));

        List<VendorResponse> responses = vendorService.getAllVendors();

        assertEquals(1, responses.size());
        assertEquals("ABC Electricals", responses.get(0).name());
    }

    @Test
    void getVendorByIdThrowsWhenVendorDoesNotExist() {
        when(vendorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> vendorService.getVendorById(99L));
    }

    @Test
    void updateVendorChangesExistingVendor() {
        Vendor existing = vendor(1L, "Old name");
        when(vendorRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(vendorRepository.save(existing)).thenReturn(existing);

        VendorResponse response = vendorService.updateVendor(1L, request("New name"));

        assertEquals("New name", response.name());
        verify(vendorRepository).save(existing);
    }

    @Test
    void deleteVendorDeletesExistingVendor() {
        when(vendorRepository.findById(1L)).thenReturn(Optional.of(vendor(1L, "ABC")));

        vendorService.deleteVendor(1L);

        verify(vendorRepository).delete(any(Vendor.class));
    }

    private VendorRequest request(String name) {
        return new VendorRequest(name, "9876543210", "vendor@example.com",
                "Main Road", "GST123", "Example Bank", "123456789");
    }

    private Vendor vendor(Long id, String name) {
        Vendor vendor = new Vendor();
        vendor.setId(id);
        vendor.setName(name);
        return vendor;
    }
}

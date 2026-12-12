package com.stockmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockmanagement.dto.response.VendorResponse;
import com.stockmanagement.exception.DuplicateResourceException;
import com.stockmanagement.exception.GlobalExceptionHandler;
import com.stockmanagement.exception.ResourceNotFoundException;
import com.stockmanagement.service.VendorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class VendorControllerTest {

    @Mock
    private VendorService vendorService;

    @InjectMocks
    private VendorController vendorController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(vendorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createVendorReturnsCreatedResponse() throws Exception {
        when(vendorService.createVendor(any())).thenReturn(
                new VendorResponse(1L, "ABC Electricals", null, null,
                        null, null, null, null));

        mockMvc.perform(post("/api/vendors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"ABC Electricals"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("ABC Electricals"));
    }

    @Test
    void createVendorRejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/vendors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        verify(vendorService, never()).createVendor(any());
    }

    @Test
    void createVendorReturnsConflictForDuplicateGstNumber() throws Exception {
        when(vendorService.createVendor(any()))
                .thenThrow(new DuplicateResourceException("GST number already exists."));

        mockMvc.perform(post("/api/vendors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"ABC Electricals","gstNumber":"GST123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("GST number already exists."));
    }

    @Test
    void getAllVendorsReturnsResponseList() throws Exception {
        when(vendorService.getAllVendors()).thenReturn(List.of(
                new VendorResponse(1L, "ABC Electricals", null, null,
                        null, null, null, null)));

        mockMvc.perform(get("/api/vendors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("ABC Electricals"));
    }

    @Test
    void getMissingVendorReturnsNotFound() throws Exception {
        when(vendorService.getVendorById(99L))
                .thenThrow(new ResourceNotFoundException("Vendor not found with ID: 99"));

        mockMvc.perform(get("/api/vendors/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteVendorReturnsNoContent() throws Exception {
        doNothing().when(vendorService).deleteVendor(1L);

        mockMvc.perform(delete("/api/vendors/1"))
                .andExpect(status().isNoContent());

        verify(vendorService).deleteVendor(eq(1L));
    }
}

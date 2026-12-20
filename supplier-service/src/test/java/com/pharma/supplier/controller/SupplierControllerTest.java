package com.pharma.supplier.controller;

import com.pharma.supplier.model.Supplier;
import com.pharma.supplier.service.SupplierService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierControllerTest {

    @Mock
    private SupplierService service;

    @InjectMocks
    private SupplierController controller;

    private Supplier supplier() {
        Supplier supplier = new Supplier();
        supplier.setId(1L);
        supplier.setCompanyName("Test Pharma");
        return supplier;
    }

    @Test
    void shouldGetAllSuppliers() {
        when(service.findAll()).thenReturn(List.of(supplier()));

        var response = controller.getAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void shouldGetSupplierById() {
        when(service.findById(1L)).thenReturn(supplier());

        var response = controller.getById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Test Pharma", response.getBody().getCompanyName());
    }

    @Test
    void shouldCreateSupplier() {
        Supplier supplier = supplier();
        when(service.create(supplier)).thenReturn(supplier);

        var response = controller.create(supplier);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(supplier, response.getBody());
    }

    @Test
    void shouldUpdateSupplier() {
        Supplier supplier = supplier();
        when(service.update(1L, supplier)).thenReturn(supplier);

        var response = controller.update(1L, supplier);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(supplier, response.getBody());
    }

    @Test
    void shouldDeleteSupplier() {
        var response = controller.delete(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Supplier deleted successfully",
                response.getBody().get("message"));
        verify(service).delete(1L);
    }

    @Test
    void shouldReturnHealthyStatus() {
        var response = controller.health();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("UP", response.getBody().get("status"));
        assertEquals("supplier-service", response.getBody().get("service"));
    }
}

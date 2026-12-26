package com.pharma.supplier.service;

import com.pharma.supplier.model.Supplier;
import com.pharma.supplier.repository.SupplierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    private SupplierRepository repository;

    @InjectMocks
    private SupplierService service;

    private Supplier supplier() {
        Supplier supplier = new Supplier();
        supplier.setId(1L);
        supplier.setSupplierCode("SUP-001");
        supplier.setCompanyName("Test Pharma");
        supplier.setEmail("test@example.com");
        supplier.setStatus(Supplier.Status.ACTIVE);
        return supplier;
    }

    @Test
    void shouldFindAllSuppliers() {
        when(repository.findAll()).thenReturn(List.of(supplier()));

        assertEquals(1, service.findAll().size());
        verify(repository).findAll();
    }

    @Test
    void shouldFindSupplierById() {
        when(repository.findById(1L)).thenReturn(Optional.of(supplier()));

        assertEquals("Test Pharma", service.findById(1L).getCompanyName());
    }

    @Test
    void shouldThrowWhenSupplierDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.findById(99L));

        assertEquals("Supplier not found with id: 99", exception.getMessage());
    }

    @Test
    void shouldCreateSupplier() {
        Supplier supplier = supplier();
        when(repository.save(supplier)).thenReturn(supplier);

        assertEquals(supplier, service.create(supplier));
        verify(repository).save(supplier);
    }

    @Test
    void shouldUpdateSupplier() {
        Supplier existing = supplier();
        Supplier updated = new Supplier();
        updated.setCompanyName("Updated Pharma");
        updated.setContactPerson("John");
        updated.setEmail("new@example.com");
        updated.setPhone("123456789");
        updated.setStatus(Supplier.Status.INACTIVE);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Supplier result = service.update(1L, updated);

        assertEquals("Updated Pharma", result.getCompanyName());
        assertEquals("John", result.getContactPerson());
        assertEquals("new@example.com", result.getEmail());
        assertEquals("123456789", result.getPhone());
        assertEquals(Supplier.Status.INACTIVE, result.getStatus());
        verify(repository).save(existing);
    }

    @Test
    void shouldDeleteSupplier() {
        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void shouldFindActiveSuppliers() {
        when(repository.findAllActive()).thenReturn(List.of(supplier()));

        assertEquals(1, service.findActive().size());
        verify(repository).findAllActive();
    }
}

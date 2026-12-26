package com.pharma.supplier.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SupplierTest {

    @Test
    void shouldInitializeDefaultValues() {
        Supplier supplier = new Supplier();

        assertEquals(Supplier.Status.ACTIVE, supplier.getStatus());
        assertNotNull(supplier.getCreatedAt());
        assertNotNull(supplier.getUpdatedAt());
    }

    @Test
    void shouldUpdateTimestampBeforeUpdate() {
        Supplier supplier = new Supplier();

        supplier.preUpdate();

        assertNotNull(supplier.getUpdatedAt());
    }
}

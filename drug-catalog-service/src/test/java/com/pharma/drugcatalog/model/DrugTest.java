package com.pharma.drugcatalog.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DrugTest {

    @Test
    void defaultValuesAreInitialized() {
        Drug entity = new Drug();

        assertEquals(Drug.Status.ACTIVE, entity.getStatus());
        assertNotNull(entity.getCreatedAt());
        assertNotNull(entity.getUpdatedAt());
    }

    @Test
    void preUpdateKeepsUpdatedTimestampInitialized() {
        Drug entity = new Drug();

        entity.preUpdate();

        assertNotNull(entity.getUpdatedAt());
    }
}

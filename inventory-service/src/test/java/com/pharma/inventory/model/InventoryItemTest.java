package com.pharma.inventory.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventoryItemTest {

    @Test
    void defaultValuesAreInitialized() {
        InventoryItem entity = new InventoryItem();

        assertEquals(InventoryItem.Status.ACTIVE, entity.getStatus());
        assertNotNull(entity.getCreatedAt());
        assertNotNull(entity.getUpdatedAt());
    }

    @Test
    void preUpdateKeepsUpdatedTimestampInitialized() {
        InventoryItem entity = new InventoryItem();

        entity.preUpdate();

        assertNotNull(entity.getUpdatedAt());
    }
}

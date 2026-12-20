package com.pharma.manufacturing.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BatchTest {

    @Test
    void defaultValuesAreInitialized() {
        Batch entity = new Batch();

        assertEquals(Batch.Status.SCHEDULED, entity.getStatus());
        assertNotNull(entity.getCreatedAt());
        assertNotNull(entity.getUpdatedAt());
    }

    @Test
    void preUpdateKeepsUpdatedTimestampInitialized() {
        Batch entity = new Batch();

        entity.preUpdate();

        assertNotNull(entity.getUpdatedAt());
    }
}

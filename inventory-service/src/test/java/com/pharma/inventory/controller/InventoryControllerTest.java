package com.pharma.inventory.controller;

import com.pharma.inventory.model.InventoryItem;
import com.pharma.inventory.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryControllerTest {

    @Mock
    private InventoryService service;

    @InjectMocks
    private InventoryController controller;

    @Test
    void getAllReturnsServiceResults() {
        List<InventoryItem> expected = List.of(new InventoryItem());
        when(service.findAll()).thenReturn(expected);

        ResponseEntity<List<InventoryItem>> response = controller.getAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
    }

    @Test
    void getByIdReturnsRequestedEntity() {
        InventoryItem expected = new InventoryItem();
        when(service.findById(1L)).thenReturn(expected);

        ResponseEntity<InventoryItem> response = controller.getById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
    }

    @Test
    void createReturnsSavedEntity() {
        InventoryItem entity = new InventoryItem();
        when(service.create(entity)).thenReturn(entity);

        ResponseEntity<InventoryItem> response = controller.create(entity);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(entity, response.getBody());
    }

    @Test
    void updateReturnsUpdatedEntity() {
        InventoryItem entity = new InventoryItem();
        when(service.update(1L, entity)).thenReturn(entity);

        ResponseEntity<InventoryItem> response = controller.update(1L, entity);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(entity, response.getBody());
    }

    @Test
    void deleteReturnsSuccessMessage() {
        ResponseEntity<Map<String, String>> response = controller.delete(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Inventory item deleted successfully",
                response.getBody().get("message"));
        verify(service).delete(1L);
    }

    @Test
    void healthReturnsUpStatus() {
        ResponseEntity<Map<String, String>> response = controller.health();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("UP", response.getBody().get("status"));
        assertEquals("inventory-service", response.getBody().get("service"));
    }
}

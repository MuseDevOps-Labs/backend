package com.pharma.manufacturing.controller;

import com.pharma.manufacturing.model.Batch;
import com.pharma.manufacturing.service.BatchService;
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
class BatchControllerTest {

    @Mock
    private BatchService service;

    @InjectMocks
    private BatchController controller;

    @Test
    void getAllReturnsServiceResults() {
        List<Batch> expected = List.of(new Batch());
        when(service.findAll()).thenReturn(expected);

        ResponseEntity<List<Batch>> response = controller.getAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
    }

    @Test
    void getByIdReturnsRequestedEntity() {
        Batch expected = new Batch();
        when(service.findById(1L)).thenReturn(expected);

        ResponseEntity<Batch> response = controller.getById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
    }

    @Test
    void createReturnsSavedEntity() {
        Batch entity = new Batch();
        when(service.create(entity)).thenReturn(entity);

        ResponseEntity<Batch> response = controller.create(entity);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(entity, response.getBody());
    }

    @Test
    void updateReturnsUpdatedEntity() {
        Batch entity = new Batch();
        when(service.update(1L, entity)).thenReturn(entity);

        ResponseEntity<Batch> response = controller.update(1L, entity);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(entity, response.getBody());
    }

    @Test
    void deleteReturnsSuccessMessage() {
        ResponseEntity<Map<String, String>> response = controller.delete(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Batch deleted successfully",
                response.getBody().get("message"));
        verify(service).delete(1L);
    }

    @Test
    void healthReturnsUpStatus() {
        ResponseEntity<Map<String, String>> response = controller.health();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("UP", response.getBody().get("status"));
        assertEquals("manufacturing-service", response.getBody().get("service"));
    }
}

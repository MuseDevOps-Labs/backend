package com.pharma.drugcatalog.controller;

import com.pharma.drugcatalog.model.Drug;
import com.pharma.drugcatalog.service.DrugService;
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
class DrugControllerTest {

    @Mock
    private DrugService service;

    @InjectMocks
    private DrugController controller;

    @Test
    void getAllReturnsServiceResults() {
        List<Drug> expected = List.of(new Drug());
        when(service.findAll()).thenReturn(expected);

        ResponseEntity<List<Drug>> response = controller.getAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
    }

    @Test
    void getByIdReturnsRequestedEntity() {
        Drug expected = new Drug();
        when(service.findById(1L)).thenReturn(expected);

        ResponseEntity<Drug> response = controller.getById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
    }

    @Test
    void createReturnsSavedEntity() {
        Drug entity = new Drug();
        when(service.create(entity)).thenReturn(entity);

        ResponseEntity<Drug> response = controller.create(entity);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(entity, response.getBody());
    }

    @Test
    void updateReturnsUpdatedEntity() {
        Drug entity = new Drug();
        when(service.update(1L, entity)).thenReturn(entity);

        ResponseEntity<Drug> response = controller.update(1L, entity);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(entity, response.getBody());
    }

    @Test
    void deleteReturnsSuccessMessage() {
        ResponseEntity<Map<String, String>> response = controller.delete(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Drug deleted successfully",
                response.getBody().get("message"));
        verify(service).delete(1L);
    }

    @Test
    void healthReturnsUpStatus() {
        ResponseEntity<Map<String, String>> response = controller.health();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("UP", response.getBody().get("status"));
        assertEquals("drug-catalog-service", response.getBody().get("service"));
    }
}

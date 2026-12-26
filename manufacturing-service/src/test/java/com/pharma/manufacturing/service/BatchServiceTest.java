package com.pharma.manufacturing.service;

import com.pharma.manufacturing.model.Batch;
import com.pharma.manufacturing.repository.BatchRepository;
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
class BatchServiceTest {

    @Mock
    private BatchRepository repository;

    @InjectMocks
    private BatchService service;

    @Test
    void findAllReturnsRepositoryResults() {
        List<Batch> expected = List.of(new Batch());
        when(repository.findAll()).thenReturn(expected);

        assertEquals(expected, service.findAll());
        verify(repository).findAll();
    }

    @Test
    void findByIdReturnsEntity() {
        Batch expected = new Batch();
        when(repository.findById(1L)).thenReturn(Optional.of(expected));

        assertSame(expected, service.findById(1L));
    }

    @Test
    void findByIdThrowsWhenEntityDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.findById(99L));

        assertEquals("Batch not found with id: 99", exception.getMessage());
    }

    @Test
    void createSavesEntity() {
        Batch entity = new Batch();
        when(repository.save(entity)).thenReturn(entity);

        assertSame(entity, service.create(entity));
        verify(repository).save(entity);
    }

    @Test
    void updateChangesExpectedFields() {
        Batch existing = new Batch();
        Batch updated = new Batch();


        updated.setProductName("Updated product");
        updated.setQuantity(50);
        updated.setScheduledDate(java.time.LocalDate.of(2027, 1, 15));
        updated.setAssignedLine("Line B");
        updated.setStatus(Batch.Status.IN_PROGRESS);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Batch result = service.update(1L, updated);

        assertEquals("Updated product", result.getProductName());
        assertEquals(50, result.getQuantity());
        assertEquals(java.time.LocalDate.of(2027, 1, 15), result.getScheduledDate());
        assertEquals("Line B", result.getAssignedLine());
        assertEquals(Batch.Status.IN_PROGRESS, result.getStatus());
        verify(repository).save(existing);

    }

    @Test
    void deleteRemovesEntityById() {
        service.delete(5L);

        verify(repository).deleteById(5L);
    }

    @Test
    void findActiveReturnsRepositoryResults() {
        List<Batch> expected = List.of(new Batch());
        when(repository.findAllActive()).thenReturn(expected);

        assertEquals(expected, service.findActive());
        verify(repository).findAllActive();
    }
}
